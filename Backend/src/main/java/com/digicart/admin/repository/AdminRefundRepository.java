package com.digicart.admin.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.digicart.admin.model.AdminRefund;
import jakarta.persistence.LockModeType;

public interface AdminRefundRepository extends JpaRepository<AdminRefund, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from AdminRefund r where r.order.id = :orderId")
    Optional<AdminRefund> findForUpdateByOrderId(@Param("orderId") long orderId);
    Optional<AdminRefund> findByOrder_Id(long orderId);
}
