package com.digicart.admin.model;

import java.time.LocalDateTime;

import com.digicart.auth.model.UserAccount;
import com.digicart.payment.model.PurchaseOrder;
import jakarta.persistence.*;

@Entity
@Table(name = "admin_order_events")
public class AdminOrderEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private PurchaseOrder order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "actor_user_id", nullable = false)
    private UserAccount actor;

    @Column(name = "from_status", nullable = false, length = 24)
    private String fromStatus;

    @Column(name = "to_status", nullable = false, length = 24)
    private String toStatus;

    @Column(name = "note", length = 500)
    private String note;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    protected AdminOrderEvent() { }

    public AdminOrderEvent(PurchaseOrder order, UserAccount actor, String fromStatus, String toStatus, String note) {
        this.order = order;
        this.actor = actor;
        this.fromStatus = fromStatus;
        this.toStatus = toStatus;
        this.note = note;
    }

    public Long getId() { return id; }
    public String getFromStatus() { return fromStatus; }
    public String getToStatus() { return toStatus; }
    public String getNote() { return note; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getActorName() { return actor.getFirstName() + " " + actor.getLastName(); }
}
