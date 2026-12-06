package com.digicart.payment.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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
@Table(name = "payment_attempts")
public class PaymentAttempt {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private PurchaseOrder order;

    @Column(name = "provider", length = 24, nullable = false)
    private String provider = "RAZORPAY";

    @Column(name = "provider_order_id", length = 100, unique = true)
    private String providerOrderId;

    @Column(name = "provider_payment_id", length = 100, unique = true)
    private String providerPaymentId;

    @Column(name = "status", length = 32, nullable = false)
    private String status = "PENDING";

    @Column(name = "amount", precision = 19, scale = 2, nullable = false)
    private BigDecimal amount;

    @Column(name = "currency", length = 3, nullable = false)
    private String currency = "INR";

    @Column(name = "idempotency_key", length = 100, nullable = false, unique = true)
    private String idempotencyKey;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    @Column(name = "reconciled_at")
    private LocalDateTime reconciledAt;

    protected PaymentAttempt() { }

    public PaymentAttempt(PurchaseOrder order, BigDecimal amount, String idempotencyKey) {
        this.order = order;
        this.amount = amount;
        this.idempotencyKey = idempotencyKey;
        this.status = "PENDING";
    }

    public Long getId() { return id; }
    public PurchaseOrder getOrder() { return order; }
    public String getProviderOrderId() { return providerOrderId; }
    public String getProviderPaymentId() { return providerPaymentId; }
    public String getProvider() { return provider; }
    public String getStatus() { return status; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getReconciledAt() { return reconciledAt; }

    public void attachProviderOrder(String id) { this.providerOrderId = id; }
    public void reconcile() { this.reconciledAt = LocalDateTime.now(); }
    public void markSuccess(String paymentId) { this.providerPaymentId = paymentId; this.status = "SUCCESS"; reconcile(); }
    public void markTerminal(String nextStatus) {
        if (!"FAILED".equals(nextStatus) && !"CANCELLED".equals(nextStatus))
            throw new IllegalArgumentException("Invalid terminal payment status");
        this.status = nextStatus;
        reconcile();
    }
    public void markNeedsReconciliation() { this.status = "RECONCILIATION_REQUIRED"; }
}
