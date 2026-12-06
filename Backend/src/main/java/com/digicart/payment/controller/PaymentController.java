package com.digicart.payment.controller;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

import com.digicart.auth.security.AuthenticatedUser;
import com.digicart.payment.dto.CheckoutDtos.CheckoutResponse;
import com.digicart.payment.dto.CheckoutDtos.PaymentStatus;
import com.digicart.payment.dto.CheckoutDtos.VerifyRequest;
import com.digicart.payment.repository.PurchaseOrderRepository;
import com.digicart.payment.service.CheckoutService;
import com.digicart.admin.dto.AdminDtos.CouponCodeRequest;
import com.digicart.admin.dto.AdminDtos.CouponQuoteView;
import com.digicart.admin.service.CouponPromotionService;
import com.digicart.cart.service.CartService;
import java.math.BigDecimal;
import java.math.RoundingMode;

@RestController
@RequestMapping("/api/payment")
@PreAuthorize("hasRole('CUSTOMER')")
public class PaymentController {
    private final CheckoutService checkout;
    private final PurchaseOrderRepository orders;
    private final CouponPromotionService promotions;
    private final CartService cart;

    public PaymentController(CheckoutService checkout, PurchaseOrderRepository orders,
            CouponPromotionService promotions,CartService cart) {
        this.checkout = checkout; this.orders = orders;this.promotions=promotions;this.cart=cart;
    }

    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public CheckoutResponse create(@AuthenticationPrincipal AuthenticatedUser user,
            @RequestHeader("Idempotency-Key") String idempotencyKey, @RequestParam long addressId,
            @RequestParam(required=false) String couponCode) {
        return checkout.create(user.id(), idempotencyKey, addressId,couponCode);
    }

    @PostMapping("/coupon/quote") public CouponQuoteView quoteCoupon(@AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody CouponCodeRequest request) {
        var totals=cart.get(user.id());
        BigDecimal discount=promotions.quote(user.id(),request.code(),totals.subtotal());
        BigDecimal taxable=totals.subtotal().subtract(discount);
        BigDecimal gst=totals.subtotal().signum()==0?BigDecimal.ZERO.setScale(2):totals.gstAmount().multiply(taxable)
                .divide(totals.subtotal(),2,RoundingMode.HALF_UP);
        BigDecimal grand=taxable.add(totals.shippingAmount()).add(totals.platformFee()).add(gst);
        return new CouponQuoteView(request.code().trim().toUpperCase(java.util.Locale.ROOT),totals.subtotal(),discount,
                totals.shippingAmount(),totals.platformFee(),gst,grand);
    }

    @PostMapping("/verify")
    public PaymentStatus verify(@AuthenticationPrincipal AuthenticatedUser user, @RequestBody VerifyRequest request) {
        return checkout.verify(user.id(), request);
    }

    @GetMapping("/pending")
    public List<PaymentStatus> pending(@AuthenticationPrincipal AuthenticatedUser user) {
        return orders.findByUser_IdAndStatusOrderByCreatedAtDesc(user.id(), "PENDING").stream()
                .map(order -> new PaymentStatus(order.getId(), order.getStatus(), order.getTotalAmount(), "Payment status needs to be checked."))
                .toList();
    }

    @PostMapping("/return")
    public List<PaymentStatus> returnedFromCheckout(@AuthenticationPrincipal AuthenticatedUser user) {
        return orders.findByUser_IdAndStatusOrderByCreatedAtDesc(user.id(), "PENDING").stream()
                .limit(20)
                .map(order -> checkout.cancel(user.id(), order.getId()))
                .toList();
    }

    @PostMapping("/{orderId}/reconcile")
    public PaymentStatus reconcile(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable long orderId) {
        return checkout.reconcile(user.id(), orderId);
    }

    @PostMapping("/{orderId}/cancel")
    public PaymentStatus cancel(@AuthenticationPrincipal AuthenticatedUser user, @PathVariable long orderId) {
        return checkout.cancel(user.id(), orderId);
    }
}
