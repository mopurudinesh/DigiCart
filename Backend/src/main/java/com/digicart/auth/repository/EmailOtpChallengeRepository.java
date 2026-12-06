package com.digicart.auth.repository;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import com.digicart.auth.model.EmailOtpChallenge;
import com.digicart.auth.model.OtpPurpose;

public interface EmailOtpChallengeRepository extends JpaRepository<EmailOtpChallenge, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select challenge from EmailOtpChallenge challenge where challenge.email = :email and challenge.purpose = :purpose")
    Optional<EmailOtpChallenge> findForUpdate(@Param("email") String email, @Param("purpose") OtpPurpose purpose);

    @Modifying
    @Query("delete from EmailOtpChallenge challenge where challenge.expiresAt < :now")
    int deleteExpired(@Param("now") LocalDateTime now);
}
