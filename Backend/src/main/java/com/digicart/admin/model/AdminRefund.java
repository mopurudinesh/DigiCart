package com.digicart.admin.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.digicart.auth.model.UserAccount;
import com.digicart.payment.model.PurchaseOrder;
import jakarta.persistence.*;

@Entity
@Table(name = "admin_refunds")
public class AdminRefund {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @OneToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "order_id", nullable = false, unique = true)
    private PurchaseOrder order;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "requested_by", nullable = false)
    private UserAccount requestedBy;
    @Column(name = "idempotency_key", nullable = false, unique = true, length = 80) private String idempotencyKey;
    @Column(name = "provider_payment_id", nullable = false, length = 100) private String providerPaymentId;
    @Column(name = "provider_refund_id", unique = true, length = 100) private String providerRefundId;
    @Column(name = "amount", nullable = false, precision = 19, scale = 2) private BigDecimal amount;
    @Column(name = "status", nullable = false, length = 32) private String status;
    @Column(name = "result_message", length = 500) private String resultMessage;
    @Column(name = "created_at", insertable = false, updatable = false) private LocalDateTime createdAt;
    @Column(name = "updated_at", insertable = false, updatable = false) private LocalDateTime updatedAt;

    protected AdminRefund() { }
    public AdminRefund(PurchaseOrder order, UserAccount actor, String key, String paymentId, BigDecimal amount) {
        this.order=order; this.requestedBy=actor; this.idempotencyKey=key; this.providerPaymentId=paymentId;
        this.amount=amount; this.status="REQUESTED";
    }
    public Long getId(){return id;} public PurchaseOrder getOrder(){return order;}
    public String getIdempotencyKey(){return idempotencyKey;} public String getProviderPaymentId(){return providerPaymentId;}
    public String getProviderRefundId(){return providerRefundId;} public BigDecimal getAmount(){return amount;}
    public String getStatus(){return status;} public String getResultMessage(){return resultMessage;}
    public LocalDateTime getCreatedAt(){return createdAt;} public LocalDateTime getUpdatedAt(){return updatedAt;}
    public void updateProviderResult(String refundId,String nextStatus) {
        this.providerRefundId=refundId;
        this.status="processed".equalsIgnoreCase(nextStatus)?"PROCESSED":"PENDING";
        this.resultMessage=this.status.equals("PROCESSED")?"Razorpay processed this refund.":"Razorpay accepted this refund request; settlement is pending.";
    }
    public void markUncertain(){this.status="RECONCILIATION_REQUIRED";this.resultMessage="Provider response was unclear. Retry uses the same refund request key.";}
}
