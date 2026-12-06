package com.digicart.admin.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.digicart.payment.model.PaymentAttempt;

public interface AdminPaymentAttemptRepository extends JpaRepository<PaymentAttempt, Long> {
    @Query("select a from PaymentAttempt a join a.order o join o.user u where "
            + "(:search = '' or cast(o.id as string) like concat('%', :search, '%') "
            + "or lower(u.email) like lower(concat('%', :search, '%')) "
            + "or lower(u.firstName) like lower(concat('%', :search, '%')) "
            + "or lower(u.lastName) like lower(concat('%', :search, '%')) "
            + "or lower(coalesce(a.providerPaymentId,'')) like lower(concat('%', :search, '%')) "
            + "or lower(coalesce(a.providerOrderId,'')) like lower(concat('%', :search, '%'))) "
            + "and (:status = '' or a.status = :status)")
    Page<PaymentAttempt> search(@Param("search") String search, @Param("status") String status, Pageable pageable);
}
