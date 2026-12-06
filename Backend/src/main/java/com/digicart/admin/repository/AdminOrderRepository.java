package com.digicart.admin.repository;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.digicart.payment.model.PurchaseOrder;
import jakarta.persistence.LockModeType;

public interface AdminOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    Page<PurchaseOrder> findByUser_IdOrderByCreatedAtDescIdDesc(long userId,Pageable pageable);
    @Query("select o from PurchaseOrder o join o.user u where "
            + "(:search = '' or cast(o.id as string) like concat('%', :search, '%') "
            + "or lower(u.email) like lower(concat('%', :search, '%')) "
            + "or lower(u.firstName) like lower(concat('%', :search, '%')) "
            + "or lower(u.lastName) like lower(concat('%', :search, '%'))) "
            + "and (:paymentStatus = '' or o.status = :paymentStatus) "
            + "and (:fulfillmentStatus = '' or o.fulfillmentStatus = :fulfillmentStatus)")
    Page<PurchaseOrder> search(@Param("search") String search,
            @Param("paymentStatus") String paymentStatus,
            @Param("fulfillmentStatus") String fulfillmentStatus, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from PurchaseOrder o where o.id = :id")
    Optional<PurchaseOrder> findByIdForUpdate(@Param("id") long id);
}
