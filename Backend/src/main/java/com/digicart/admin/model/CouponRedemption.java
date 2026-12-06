package com.digicart.admin.model;

import java.math.BigDecimal;

import com.digicart.auth.model.UserAccount;
import com.digicart.payment.model.PurchaseOrder;
import jakarta.persistence.*;

@Entity
@Table(name="coupon_redemptions")
public class CouponRedemption {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="coupon_id",nullable=false) private Coupon coupon;
    @OneToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="order_id",nullable=false,unique=true) private PurchaseOrder order;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="user_id",nullable=false) private UserAccount user;
    @Column(name="discount_amount",nullable=false,precision=19,scale=2) private BigDecimal discountAmount;
    @Column(nullable=false,length=12) private String status;
    protected CouponRedemption() { }
    public CouponRedemption(Coupon coupon,PurchaseOrder order,UserAccount user,BigDecimal discountAmount) {
        this.coupon=coupon;this.order=order;this.user=user;this.discountAmount=discountAmount;this.status="RESERVED";
    }
    public Long getId(){return id;} public Coupon getCoupon(){return coupon;} public PurchaseOrder getOrder(){return order;}
    public UserAccount getUser(){return user;} public BigDecimal getDiscountAmount(){return discountAmount;} public String getStatus(){return status;}
    public void markRedeemed(){this.status="REDEEMED";} public void release(){if("RESERVED".equals(status))this.status="RELEASED";}
}
