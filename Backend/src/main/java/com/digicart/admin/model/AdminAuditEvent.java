package com.digicart.admin.model;

import com.digicart.auth.model.UserAccount;
import jakarta.persistence.*;

@Entity
@Table(name = "admin_audit_events")
public class AdminAuditEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "actor_user_id", nullable = false)
    private UserAccount actor;
    @Column(name = "target_type", nullable = false, length = 40)
    private String targetType;
    @Column(name = "target_id", nullable = false)
    private long targetId;
    @Column(name = "action", nullable = false, length = 40)
    private String action;
    @Column(name = "details", nullable = false, columnDefinition = "TEXT")
    private String details;
    protected AdminAuditEvent() { }
    public AdminAuditEvent(UserAccount actor, String targetType, long targetId, String action, String details) {
        this.actor = actor; this.targetType = targetType; this.targetId = targetId; this.action = action; this.details = details;
    }
}
