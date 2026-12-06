package com.digicart.admin.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.digicart.admin.model.AdminOrderEvent;

public interface AdminOrderEventRepository extends JpaRepository<AdminOrderEvent, Long> {
    List<AdminOrderEvent> findByOrder_IdOrderByCreatedAtDesc(long orderId);
}
