package com.digicart.payment.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.digicart.auth.model.UserAccount;
import com.digicart.account.model.CustomerAddress;
import com.digicart.admin.model.Coupon;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "orders")
public class PurchaseOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserAccount user;

    @Column(name = "status", length = 30, nullable = false)
    private String status;

    @Column(name = "fulfillment_status", length = 24, nullable = false)
    private String fulfillmentStatus = "UNFULFILLED";

    @Column(name = "refund_status", length = 24, nullable = false)
    private String refundStatus = "NONE";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coupon_id") private Coupon coupon;
    @Column(name = "coupon_code", length = 40) private String couponCode;
    @Column(name = "discount_amount", precision = 19, scale = 2, nullable = false) private BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "subtotal_amount", precision = 19, scale = 2, nullable = false)
    private BigDecimal subtotal;

    @Column(name = "shipping_amount", precision = 19, scale = 2, nullable = false)
    private BigDecimal shippingAmount;

    @Column(name = "platform_fee", precision = 19, scale = 2, nullable = false)
    private BigDecimal platformFee;

    @Column(name = "gst_amount", precision = 19, scale = 2, nullable = false)
    private BigDecimal gstAmount;

    @Column(name = "total_amount", precision = 19, scale = 2, nullable = false)
    private BigDecimal totalAmount;

    @Column(name = "currency", length = 3, nullable = false)
    private String currency = "INR";

    @Column(name = "razorpay_order_id", length = 100, unique = true)
    private String razorpayOrderId;

    @Column(name = "razorpay_payment_id", length = 100, unique = true)
    private String razorpayPaymentId;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    @Column(name = "inventory_reservation_active", nullable = false)
    private boolean inventoryReservationActive;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "delivery_address_id") private Long deliveryAddressId;
    @Column(name = "delivery_label", length = 40) private String deliveryLabel;
    @Column(name = "delivery_recipient_name", length = 120) private String deliveryRecipientName;
    @Column(name = "delivery_phone_number", length = 20) private String deliveryPhoneNumber;
    @Column(name = "delivery_address_line1", length = 180) private String deliveryAddressLine1;
    @Column(name = "delivery_address_line2", length = 180) private String deliveryAddressLine2;
    @Column(name = "delivery_city", length = 100) private String deliveryCity;
    @Column(name = "delivery_state", length = 100) private String deliveryState;
    @Column(name = "delivery_postal_code", length = 20) private String deliveryPostalCode;
    @Column(name = "delivery_country", length = 80) private String deliveryCountry;

    protected PurchaseOrder() { }

    public PurchaseOrder(UserAccount user, BigDecimal subtotal, BigDecimal shippingAmount,
            BigDecimal platformFee, BigDecimal gstAmount, BigDecimal totalAmount,
            LocalDateTime expiresAt) {
        this.user = user;
        this.status = "PENDING";
        this.subtotal = subtotal;
        this.shippingAmount = shippingAmount;
        this.platformFee = platformFee;
        this.gstAmount = gstAmount;
        this.totalAmount = totalAmount;
        this.currency = "INR";
        this.expiresAt = expiresAt;
    }

    public Long getId() { return id; }
    public UserAccount getUser() { return user; }
    public String getStatus() { return status; }
    public String getFulfillmentStatus() { return fulfillmentStatus; }
    public String getRefundStatus() { return refundStatus; }
    public String getCouponCode() { return couponCode; }
    public BigDecimal getDiscountAmount() { return discountAmount; }
    public BigDecimal getSubtotal() { return subtotal; }
    public BigDecimal getShippingAmount() { return shippingAmount; }
    public BigDecimal getPlatformFee() { return platformFee; }
    public BigDecimal getGstAmount() { return gstAmount; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getCurrency() { return currency; }
    public String getRazorpayOrderId() { return razorpayOrderId; }
    public String getRazorpayPaymentId() { return razorpayPaymentId; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getPaidAt() { return paidAt; }
    public boolean isInventoryReservationActive() { return inventoryReservationActive; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public Long getDeliveryAddressId() { return deliveryAddressId; }
    public String getDeliveryLabel() { return deliveryLabel; }
    public String getDeliveryRecipientName() { return deliveryRecipientName; }
    public String getDeliveryPhoneNumber() { return deliveryPhoneNumber; }
    public String getDeliveryAddressLine1() { return deliveryAddressLine1; }
    public String getDeliveryAddressLine2() { return deliveryAddressLine2; }
    public String getDeliveryCity() { return deliveryCity; }
    public String getDeliveryState() { return deliveryState; }
    public String getDeliveryPostalCode() { return deliveryPostalCode; }
    public String getDeliveryCountry() { return deliveryCountry; }

    public void setDeliveryAddress(CustomerAddress address) {
        this.deliveryAddressId=address.getId(); this.deliveryLabel=address.getLabel();
        this.deliveryRecipientName=address.getRecipientName(); this.deliveryPhoneNumber=address.getPhoneNumber();
        this.deliveryAddressLine1=address.getAddressLine1(); this.deliveryAddressLine2=address.getAddressLine2();
        this.deliveryCity=address.getCity(); this.deliveryState=address.getState();
        this.deliveryPostalCode=address.getPostalCode(); this.deliveryCountry=address.getCountry();
    }

    public void attachRazorpayOrder(String providerOrderId) { this.razorpayOrderId = providerOrderId; }
    public void reserveInventory() { this.inventoryReservationActive = true; }
    public void finalizeInventory() { this.inventoryReservationActive = false; }
    public void releaseInventory() { this.inventoryReservationActive = false; }
    public void markSuccess(String paymentId, LocalDateTime paidAt) {
        this.status = "SUCCESS";
        this.razorpayPaymentId = paymentId;
        this.paidAt = paidAt;
        this.inventoryReservationActive = false;
    }
    public void markTerminal(String nextStatus) {
        if (!"FAILED".equals(nextStatus) && !"CANCELLED".equals(nextStatus) && !"EXPIRED".equals(nextStatus))
            throw new IllegalArgumentException("Invalid terminal order status");
        this.status = nextStatus;
    }

    public void updateFulfillmentStatus(String nextStatus) {
        if (!java.util.Set.of("UNFULFILLED", "PROCESSING", "SHIPPED", "DELIVERED").contains(nextStatus))
            throw new IllegalArgumentException("Invalid fulfillment status");
        this.fulfillmentStatus = nextStatus;
    }

    public void updateRefundStatus(String nextStatus) {
        if (!java.util.Set.of("NONE", "REQUESTED", "PENDING", "PROCESSED", "RECONCILIATION_REQUIRED").contains(nextStatus))
            throw new IllegalArgumentException("Invalid refund status");
        this.refundStatus = nextStatus;
    }

    public void applyCoupon(Coupon coupon, BigDecimal discountAmount) {
        this.coupon = coupon;
        this.couponCode = coupon == null ? null : coupon.getCode();
        this.discountAmount = discountAmount == null ? BigDecimal.ZERO : discountAmount;
    }
}
