package com.digicart.admin.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.digicart.admin.model.InventoryAdjustment;

public interface InventoryAdjustmentRepository extends JpaRepository<InventoryAdjustment,Long> {
    Page<InventoryAdjustment> findAllByOrderByCreatedAtDescIdDesc(Pageable pageable);
    Page<InventoryAdjustment> findByProduct_NameContainingIgnoreCaseOrderByCreatedAtDescIdDesc(String productName,Pageable pageable);
}
