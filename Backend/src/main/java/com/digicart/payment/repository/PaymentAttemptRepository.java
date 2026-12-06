package com.digicart.payment.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import com.digicart.payment.model.PaymentAttempt;
import jakarta.persistence.LockModeType;

public interface PaymentAttemptRepository extends JpaRepository<PaymentAttempt, Long> {
    Optional<PaymentAttempt> findByIdempotencyKey(String idempotencyKey);
    Optional<PaymentAttempt> findFirstByOrder_IdOrderByIdDesc(long orderId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select attempt from PaymentAttempt attempt where attempt.order.id = :orderId")
    Optional<PaymentAttempt> findForUpdateByOrderId(@Param("orderId") long orderId);
}
