package com.digicart.catalog.product.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.digicart.catalog.product.entity.ProductVariant;

public interface ProductVariantRepository extends JpaRepository<ProductVariant,Long> {
    boolean existsBySkuIgnoreCase(String sku);
    boolean existsBySkuIgnoreCaseAndIdNot(String sku,long id);
    List<ProductVariant> findAllByProduct_IdAndActiveTrueOrderByIdAsc(long productId);
    List<ProductVariant> findAllByProduct_IdOrderByIdAsc(long productId);
    @Query("select v from ProductVariant v where v.product.id in :productIds order by v.product.id,v.id")
    List<ProductVariant> findAllForProducts(@Param("productIds")Collection<Long> productIds);
    @Query("select distinct v.product.id from ProductVariant v where v.product.id in :productIds and v.active=true")
    List<Long> findProductIdsWithActiveVariants(@Param("productIds")Collection<Long> productIds);
    Optional<ProductVariant> findByIdAndProduct_IdAndActiveTrue(long variantId,long productId);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from ProductVariant v where v.id=:id and v.product.id=:productId")
    Optional<ProductVariant> findForUpdate(@Param("id")long id,@Param("productId")long productId);
    @Modifying
    @Query("update ProductVariant v set v.stock=v.stock-:quantity where v.id=:id and v.active=true and v.stock>=:quantity")
    int reserveStock(@Param("id")long id,@Param("quantity")int quantity);
    @Modifying
    @Query("update ProductVariant v set v.stock=v.stock+:quantity where v.id=:id")
    int releaseStock(@Param("id")long id,@Param("quantity")int quantity);
    @Query("select v from ProductVariant v where v.id in :ids order by v.id")
    List<ProductVariant> findAllByIds(@Param("ids")Collection<Long> ids);
}
