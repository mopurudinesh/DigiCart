package com.digicart.payment.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.digicart.payment.model.PurchaseOrder;
import jakarta.persistence.LockModeType;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    Optional<PurchaseOrder> findByIdAndUser_Id(long id, long userId);
    List<PurchaseOrder> findByUser_IdAndStatusOrderByCreatedAtDesc(long userId, String status);
    Page<PurchaseOrder> findByUser_IdAndStatusOrderByPaidAtDescIdDesc(long userId, String status, Pageable pageable);
    Page<PurchaseOrder> findByUser_IdOrderByCreatedAtDescIdDesc(long userId,Pageable pageable);
    Optional<PurchaseOrder> findByIdAndUser_IdAndStatus(long id, long userId, String status);
    java.util.Optional<PurchaseOrder> findFirstByUser_IdAndStatusOrderByCreatedAtDesc(long userId, String status);
    List<PurchaseOrder> findByUser_IdAndStatusInOrderByCreatedAtDesc(long userId, List<String> statuses);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select orders from PurchaseOrder orders where orders.id = :id")
    Optional<PurchaseOrder> findByIdForUpdate(@Param("id") long id);

    @Query("select orders.id from PurchaseOrder orders where orders.status = 'PENDING' "
            + "and orders.inventoryReservationActive = true and orders.expiresAt <= :now")
    List<Long> findExpiredReservationIds(@Param("now") LocalDateTime now);
}
