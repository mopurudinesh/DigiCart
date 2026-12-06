package com.digicart.catalog.product.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.digicart.catalog.product.entity.ProductImage;

public interface ProductSalesRepository extends JpaRepository<ProductImage, Long> {
    @Query(value = "select i.product_id from order_items i join orders o on o.id=i.order_id "
            + "where o.status='SUCCESS' and i.product_id is not null "
            + "group by i.product_id order by sum(i.quantity) desc, i.product_id asc limit :limit", nativeQuery = true)
    List<Long> bestSellingProductIds(@Param("limit") int limit);
}
