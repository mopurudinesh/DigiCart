package com.digicart.auth.model;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;

@Entity
@Table(name = "email_otp_challenges",
        uniqueConstraints = @UniqueConstraint(name = "uk_email_otp_purpose", columnNames = {"email", "purpose"}),
        indexes = @Index(name = "idx_email_otp_expiry", columnList = "expires_at"))
public class EmailOtpChallenge {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 254)
    private String email;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 24)
    private OtpPurpose purpose;
    @Column(name = "first_name", length = 80)
    private String firstName;
    @Column(name = "last_name", length = 80)
    private String lastName;
    @Column(name = "password_hash", length = 255)
    private String passwordHash;
    @Column(name = "phone_number", length = 20)
    private String phoneNumber;
    @Column(name = "otp_hash", nullable = false, length = 64)
    private String otpHash;
    @Column(name = "failed_attempts", nullable = false)
    private int failedAttempts;
    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;
    @Column(name = "last_sent_at", nullable = false)
    private LocalDateTime lastSentAt;
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected EmailOtpChallenge() { }

    public EmailOtpChallenge(String email, OtpPurpose purpose, String firstName, String lastName,
            String passwordHash, String phoneNumber, String otpHash, LocalDateTime expiresAt, LocalDateTime lastSentAt) {
        this.email=email; this.purpose=purpose; this.firstName=firstName; this.lastName=lastName;
        this.passwordHash=passwordHash; this.phoneNumber=phoneNumber; this.otpHash=otpHash;
        this.expiresAt=expiresAt; this.lastSentAt=lastSentAt;
    }

    public void replaceCode(String otpHash, LocalDateTime expiresAt, LocalDateTime sentAt) {
        this.otpHash=otpHash; this.expiresAt=expiresAt; this.lastSentAt=sentAt; this.failedAttempts=0;
    }
    public void replaceRegistration(String firstName, String lastName, String passwordHash, String phoneNumber,
            String otpHash, LocalDateTime expiresAt, LocalDateTime sentAt) {
        this.firstName=firstName; this.lastName=lastName; this.passwordHash=passwordHash; this.phoneNumber=phoneNumber;
        replaceCode(otpHash,expiresAt,sentAt);
    }
    public void recordFailure() { this.failedAttempts=Math.min(this.failedAttempts+1,5); }
    @PrePersist
    void initializeTimestamps() {
        LocalDateTime now=LocalDateTime.now(java.time.ZoneOffset.UTC);
        if(createdAt==null) createdAt=now;
        updatedAt=now;
    }
    @PreUpdate
    void updateTimestamp() { updatedAt=LocalDateTime.now(java.time.ZoneOffset.UTC); }
    public Long getId() { return id; }
    public String getEmail() { return email; }
    public OtpPurpose getPurpose() { return purpose; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getPasswordHash() { return passwordHash; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getOtpHash() { return otpHash; }
    public int getFailedAttempts() { return failedAttempts; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public LocalDateTime getLastSentAt() { return lastSentAt; }
}
