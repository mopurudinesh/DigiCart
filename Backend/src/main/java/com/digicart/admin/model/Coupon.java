package com.digicart.admin.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.digicart.auth.model.UserAccount;
import jakarta.persistence.*;

@Entity
@Table(name = "coupons")
public class Coupon {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,unique=true,length=40) private String code;
    @Column(name="discount_type",nullable=false,length=12) private String discountType;
    @Column(name="discount_value",nullable=false,precision=12,scale=2) private BigDecimal discountValue;
    @Column(name="min_subtotal",nullable=false,precision=19,scale=2) private BigDecimal minSubtotal;
    @Column(name="max_discount",precision=19,scale=2) private BigDecimal maxDiscount;
    @Column(name="starts_at") private LocalDateTime startsAt;
    @Column(name="ends_at") private LocalDateTime endsAt;
    @Column(name="usage_limit") private Integer usageLimit;
    @Column(name="per_customer_limit",nullable=false) private int perCustomerLimit;
    @Column(nullable=false) private boolean active;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="created_by",nullable=false) private UserAccount createdBy;
    @Column(name="created_at",insertable=false,updatable=false) private LocalDateTime createdAt;
    @Column(name="updated_at",insertable=false,updatable=false) private LocalDateTime updatedAt;
    protected Coupon() { }
    public Coupon(String code,String type,BigDecimal value,BigDecimal minSubtotal,BigDecimal maxDiscount,
            LocalDateTime startsAt,LocalDateTime endsAt,Integer usageLimit,int perCustomerLimit,boolean active,UserAccount actor) {
        this.code=code;this.discountType=type;this.discountValue=value;this.minSubtotal=minSubtotal;
        this.maxDiscount=maxDiscount;this.startsAt=startsAt;this.endsAt=endsAt;this.usageLimit=usageLimit;
        this.perCustomerLimit=perCustomerLimit;this.active=active;this.createdBy=actor;
    }
    public Long getId(){return id;} public String getCode(){return code;} public String getDiscountType(){return discountType;}
    public BigDecimal getDiscountValue(){return discountValue;} public BigDecimal getMinSubtotal(){return minSubtotal;}
    public BigDecimal getMaxDiscount(){return maxDiscount;} public LocalDateTime getStartsAt(){return startsAt;}
    public LocalDateTime getEndsAt(){return endsAt;} public Integer getUsageLimit(){return usageLimit;}
    public int getPerCustomerLimit(){return perCustomerLimit;} public boolean isActive(){return active;}
    public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getUpdatedAt(){return updatedAt;}
    public void update(String code,String type,BigDecimal value,BigDecimal minSubtotal,BigDecimal maxDiscount,
            LocalDateTime startsAt,LocalDateTime endsAt,Integer usageLimit,int perCustomerLimit,boolean active) {
        this.code=code;this.discountType=type;this.discountValue=value;this.minSubtotal=minSubtotal;
        this.maxDiscount=maxDiscount;this.startsAt=startsAt;this.endsAt=endsAt;this.usageLimit=usageLimit;
        this.perCustomerLimit=perCustomerLimit;this.active=active;
    }
}
