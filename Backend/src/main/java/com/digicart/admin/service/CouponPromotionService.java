package com.digicart.admin.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.digicart.admin.dto.AdminDtos.CouponAdminView;
import com.digicart.admin.dto.AdminDtos.CouponRequest;
import com.digicart.admin.model.AdminAuditEvent;
import com.digicart.admin.model.Coupon;
import com.digicart.admin.model.CouponRedemption;
import com.digicart.admin.repository.AdminAuditEventRepository;
import com.digicart.admin.repository.CouponRepository;
import com.digicart.admin.repository.CouponRedemptionRepository;
import com.digicart.auth.model.UserAccount;
import com.digicart.auth.repository.UserAccountRepository;
import com.digicart.auth.security.AuthenticatedUser;
import com.digicart.payment.model.PurchaseOrder;
import com.digicart.payment.service.PaymentProblem;

@Service
public class CouponPromotionService {
    private static final List<String> HELD = List.of("RESERVED","REDEEMED");
    private final CouponRepository coupons;
    private final CouponRedemptionRepository redemptions;
    private final UserAccountRepository users;
    private final AdminAuditEventRepository audit;

    public CouponPromotionService(CouponRepository coupons,CouponRedemptionRepository redemptions,
            UserAccountRepository users,AdminAuditEventRepository audit) {
        this.coupons=coupons;this.redemptions=redemptions;this.users=users;this.audit=audit;
    }

    @Transactional(readOnly=true)
    public List<CouponAdminView> list() { return coupons.findAllByOrderByCreatedAtDescIdDesc().stream().map(this::toView).toList(); }

    @Transactional
    public CouponAdminView create(CouponRequest request,AuthenticatedUser principal) {
        CouponRequest safe=validate(request);
        if(coupons.existsByCodeIgnoreCase(safe.code()))throw new AdminProblem(HttpStatus.CONFLICT,"COUPON_EXISTS","A coupon with this code already exists.");
        UserAccount actor=users.findById(principal.id()).orElseThrow(()->new AdminProblem(HttpStatus.UNAUTHORIZED,"ADMIN_ACCOUNT_NOT_FOUND","Administrator account is no longer available."));
        Coupon coupon=coupons.saveAndFlush(new Coupon(safe.code().toUpperCase(Locale.ROOT),safe.discountType(),safe.discountValue(),safe.minSubtotal(),safe.maxDiscount(),safe.startsAt(),safe.endsAt(),safe.usageLimit(),safe.perCustomerLimit(),safe.active(),actor));
        audit.save(new AdminAuditEvent(actor,"COUPON",coupon.getId(),"CREATE","{\"code\":\""+coupon.getCode()+"\"}"));
        return toView(coupon);
    }

    @Transactional
    public CouponAdminView update(long id,CouponRequest request,AuthenticatedUser principal) {
        CouponRequest safe=validate(request);
        Coupon coupon=coupons.findById(id).orElseThrow(()->new AdminProblem(HttpStatus.NOT_FOUND,"COUPON_NOT_FOUND","Coupon not found."));
        String code=safe.code().toUpperCase(Locale.ROOT);
        if(coupons.existsByCodeIgnoreCaseAndIdNot(code,id))throw new AdminProblem(HttpStatus.CONFLICT,"COUPON_EXISTS","A coupon with this code already exists.");
        coupon.update(code,safe.discountType(),safe.discountValue(),safe.minSubtotal(),safe.maxDiscount(),safe.startsAt(),safe.endsAt(),safe.usageLimit(),safe.perCustomerLimit(),safe.active());
        audit(principal,id,safe.active()?"UPDATE":"DISABLE");
        return toView(coupon);
    }

    @Transactional
    public CouponAdminView setActive(long id,boolean active,AuthenticatedUser principal) {
        Coupon coupon=coupons.findById(id).orElseThrow(()->new AdminProblem(HttpStatus.NOT_FOUND,"COUPON_NOT_FOUND","Coupon not found."));
        CouponRequest values=new CouponRequest(coupon.getCode(),coupon.getDiscountType(),coupon.getDiscountValue(),coupon.getMinSubtotal(),coupon.getMaxDiscount(),coupon.getStartsAt(),coupon.getEndsAt(),coupon.getUsageLimit(),coupon.getPerCustomerLimit(),active);
        CouponRequest safe=validate(values);
        coupon.update(safe.code(),safe.discountType(),safe.discountValue(),safe.minSubtotal(),safe.maxDiscount(),safe.startsAt(),safe.endsAt(),safe.usageLimit(),safe.perCustomerLimit(),active);
        audit(principal,id,active?"ENABLE":"DISABLE");
        return toView(coupon);
    }

    @Transactional(readOnly=true)
    public BigDecimal quote(long userId,String code,BigDecimal subtotal) {
        if(code==null||code.isBlank())return BigDecimal.ZERO.setScale(2);
        Coupon coupon=coupons.findByCodeIgnoreCase(code.trim()).orElseThrow(()->new PaymentProblem(HttpStatus.UNPROCESSABLE_ENTITY,"COUPON_INVALID","That coupon code is not valid."));
        ensureEligible(coupon,userId,subtotal,true);
        return discount(coupon,subtotal);
    }

    @Transactional
    public CouponReservation reserve(long userId,String code,BigDecimal subtotal) {
        if(code==null||code.isBlank())return null;
        Coupon coupon=coupons.findByCodeForUpdate(code.trim()).orElseThrow(()->new PaymentProblem(HttpStatus.UNPROCESSABLE_ENTITY,"COUPON_INVALID","That coupon code is not valid."));
        ensureEligible(coupon,userId,subtotal,true);
        return new CouponReservation(coupon,discount(coupon,subtotal));
    }

    @Transactional
    public void attachReservation(CouponReservation reservation,long userId,PurchaseOrder order) {
        if(reservation==null)return;
        UserAccount user=users.getReferenceById(userId);
        order.applyCoupon(reservation.coupon(),reservation.discount());
        redemptions.save(new CouponRedemption(reservation.coupon(),order,user,reservation.discount()));
    }

    @Transactional
    public void markRedeemed(long orderId) { redemptions.findByOrder_Id(orderId).ifPresent(CouponRedemption::markRedeemed); }
    @Transactional
    public void release(long orderId) { redemptions.findByOrder_Id(orderId).ifPresent(CouponRedemption::release); }

    private void ensureEligible(Coupon coupon,long userId,BigDecimal subtotal,boolean countHeld) {
        LocalDateTime now=LocalDateTime.now();
        if(!coupon.isActive()||(coupon.getStartsAt()!=null&&now.isBefore(coupon.getStartsAt()))||(coupon.getEndsAt()!=null&&now.isAfter(coupon.getEndsAt())))
            throw new PaymentProblem(HttpStatus.UNPROCESSABLE_ENTITY,"COUPON_UNAVAILABLE","This coupon is not currently available.");
        if(subtotal.compareTo(coupon.getMinSubtotal())<0)throw new PaymentProblem(HttpStatus.UNPROCESSABLE_ENTITY,"COUPON_MINIMUM_NOT_MET","Your cart does not meet this coupon's minimum purchase amount.");
        if(countHeld) {
            long total=redemptions.countByCoupon_IdAndStatusIn(coupon.getId(),HELD);
            long userCount=redemptions.countByCoupon_IdAndUser_IdAndStatusIn(coupon.getId(),userId,HELD);
            if(coupon.getUsageLimit()!=null&&total>=coupon.getUsageLimit())throw new PaymentProblem(HttpStatus.UNPROCESSABLE_ENTITY,"COUPON_LIMIT_REACHED","This coupon has reached its usage limit.");
            if(userCount>=coupon.getPerCustomerLimit())throw new PaymentProblem(HttpStatus.UNPROCESSABLE_ENTITY,"COUPON_ALREADY_USED","This account has already used this coupon the allowed number of times.");
        }
    }

    private static BigDecimal discount(Coupon coupon,BigDecimal subtotal) {
        BigDecimal value="PERCENT".equals(coupon.getDiscountType())
                ? subtotal.multiply(coupon.getDiscountValue()).divide(new BigDecimal("100"),2,RoundingMode.HALF_UP)
                : coupon.getDiscountValue();
        if(coupon.getMaxDiscount()!=null)value=value.min(coupon.getMaxDiscount());
        return value.min(subtotal).setScale(2,RoundingMode.HALF_UP);
    }

    private CouponRequest validate(CouponRequest request) {
        String type=request.discountType().toUpperCase(Locale.ROOT);
        if("PERCENT".equals(type)&&request.discountValue().compareTo(new BigDecimal("100"))>0)throw new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_COUPON_VALUE","Percentage discounts cannot exceed 100%.");
        if(request.startsAt()!=null&&request.endsAt()!=null&&!request.endsAt().isAfter(request.startsAt()))throw new AdminProblem(HttpStatus.BAD_REQUEST,"INVALID_COUPON_WINDOW","The end date must be after the start date.");
        return new CouponRequest(request.code().trim().toUpperCase(Locale.ROOT),type,request.discountValue(),request.minSubtotal(),request.maxDiscount(),request.startsAt(),request.endsAt(),request.usageLimit(),request.perCustomerLimit(),request.active());
    }

    private CouponAdminView toView(Coupon coupon) {
        return new CouponAdminView(coupon.getId(),coupon.getCode(),coupon.getDiscountType(),coupon.getDiscountValue(),coupon.getMinSubtotal(),coupon.getMaxDiscount(),coupon.getStartsAt(),coupon.getEndsAt(),coupon.getUsageLimit(),redemptions.countByCoupon_IdAndStatusIn(coupon.getId(),HELD),coupon.getPerCustomerLimit(),coupon.isActive());
    }
    private void audit(AuthenticatedUser principal,long id,String action) {
        UserAccount actor=users.getReferenceById(principal.id());audit.save(new AdminAuditEvent(actor,"COUPON",id,action,"{}"));
    }
    public record CouponReservation(Coupon coupon,BigDecimal discount) { }
}
