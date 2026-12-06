package com.digicart.cart.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.digicart.cart.entity.CartItem;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    long deleteAllByProduct_Id(long productId);
    long deleteAllByVariant_Id(long variantId);
    @EntityGraph(attributePaths = {"product", "product.category", "variant"})
    List<CartItem> findAllByUser_IdOrderByCreatedAtAscIdAsc(long userId);

    @Query("select item from CartItem item left join item.variant variant where item.user.id=:userId and item.product.id=:productId "
            + "and ((:variantId is null and variant is null) or variant.id=:variantId)")
    Optional<CartItem> findByUserProductVariant(@Param("userId")long userId,@Param("productId")long productId,@Param("variantId")Long variantId);
    @Query("delete from CartItem item where item.user.id=:userId and item.product.id=:productId and "
            + "((:variantId is null and item.variant is null) or item.variant.id=:variantId)")
    @org.springframework.data.jpa.repository.Modifying
    int deleteCustomerProductVariant(@Param("userId")long userId,@Param("productId")long productId,@Param("variantId")Long variantId);

    @Query("select coalesce(sum(item.quantity), 0) from CartItem item where item.user.id = :userId")
    long countUnitsByUserId(@Param("userId") long userId);
}
