package com.digicart.admin.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import com.digicart.payment.model.PurchaseOrder;

public interface AdminReportRepository extends Repository<PurchaseOrder, Long> {
    @Query("select count(o), coalesce(sum(o.totalAmount), 0) from PurchaseOrder o "
            + "where o.status = 'SUCCESS' and o.paidAt >= :start and o.paidAt < :end")
    List<Object[]> summarizeOrders(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query("select item.categoryName, sum(item.quantity), sum(item.lineTotal) from PurchaseOrderItem item "
            + "where item.order.status = 'SUCCESS' and item.order.paidAt >= :start and item.order.paidAt < :end "
            + "group by item.categoryName order by item.categoryName")
    List<Object[]> summarizeCategories(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query(value = "select date(date_add(o.paid_at, interval 330 minute)), coalesce(sum(o.total_amount), 0), count(*) "
            + "from orders o where o.status = 'SUCCESS' and o.paid_at >= :start and o.paid_at < :end "
            + "group by date(date_add(o.paid_at, interval 330 minute)) "
            + "order by date(date_add(o.paid_at, interval 330 minute))", nativeQuery = true)
    List<Object[]> salesByDay(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query(value = "select count(distinct o.user_id), "
            + "count(distinct case when exists (select 1 from orders prior where prior.user_id = o.user_id "
            + "and prior.status = 'SUCCESS' and prior.paid_at < :start) then o.user_id else null end) "
            + "from orders o where o.status = 'SUCCESS' and o.paid_at >= :start and o.paid_at < :end", nativeQuery = true)
    List<Object[]> summarizeCustomers(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query(value = "select i.product_id, i.product_name, i.category_name, sum(i.quantity), sum(i.line_total) "
            + "from order_items i join orders o on o.id = i.order_id "
            + "where o.status = 'SUCCESS' and o.paid_at >= :start and o.paid_at < :end and i.product_id is not null "
            + "group by i.product_id, i.product_name, i.category_name "
            + "order by sum(i.quantity) desc, sum(i.line_total) desc limit 5", nativeQuery = true)
    List<Object[]> topProducts(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Query(value = "select o.id, concat(u.first_name, ' ', u.last_name), o.status, o.total_amount, "
            + "coalesce(o.paid_at, o.created_at) from orders o join users u on u.id = o.user_id "
            + "order by o.created_at desc, o.id desc limit 6", nativeQuery = true)
    List<Object[]> recentOrders();
}
