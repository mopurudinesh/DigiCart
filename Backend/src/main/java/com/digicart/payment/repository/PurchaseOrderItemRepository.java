package com.digicart.payment.repository;

import java.util.List;
import java.util.Collection;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.digicart.payment.model.PurchaseOrderItem;

public interface PurchaseOrderItemRepository extends JpaRepository<PurchaseOrderItem, Long> {
    List<PurchaseOrderItem> findAllByOrder_IdOrderByIdAsc(long orderId);

    @Query("select item from PurchaseOrderItem item where item.order.id in :orderIds "
            + "order by item.order.id asc, item.id asc")
    List<PurchaseOrderItem> findAllByOrderIds(@Param("orderIds") Collection<Long> orderIds);

    @Query("select distinct item.order.user.id from PurchaseOrderItem item "
            + "where item.order.status = 'SUCCESS' and item.product.id = :productId "
            + "and item.order.user.id in :userIds")
    List<Long> findVerifiedPurchaserIds(@Param("productId") long productId,
            @Param("userIds") Collection<Long> userIds);
}
