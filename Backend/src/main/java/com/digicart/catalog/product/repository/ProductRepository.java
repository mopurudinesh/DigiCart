package com.digicart.catalog.product.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;

import com.digicart.catalog.product.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
    @Query("select p from Product p where (:search = '' or lower(p.name) like lower(concat('%',:search,'%')) "
            + "or lower(coalesce(p.sku,'')) like lower(concat('%',:search,'%')) "
            + "or lower(coalesce(p.brand,'')) like lower(concat('%',:search,'%'))) "
            + "and (:categoryId is null or p.category.id = :categoryId) "
            + "and (:brand = '' or lower(coalesce(p.brand,'')) = lower(:brand)) "
            + "and (:active is null or p.active = :active)")
    org.springframework.data.domain.Page<Product> searchAdminCatalog(@Param("search") String search,
            @Param("categoryId") Long categoryId,@Param("brand") String brand,@Param("active") Boolean active,
            org.springframework.data.domain.Pageable pageable);
    Page<Product> findAllByOrderByCreatedAtDescIdDesc(Pageable pageable);
    long countByActiveTrue();
    long countByActiveTrueAndStockLessThanEqual(int stock);
    long countByActiveTrueAndStockEquals(int stock);
    long countByCategory_Id(long categoryId);
    long countByBrandIgnoreCase(String brand);
    long countByBrandIgnoreCaseAndActiveTrue(String brand);
    boolean existsBySkuIgnoreCase(String sku);
    boolean existsBySkuIgnoreCaseAndIdNot(String sku, long id);
    @org.springframework.data.jpa.repository.Modifying
    @org.springframework.data.jpa.repository.Query("update Product product set product.brand = :newName where lower(product.brand) = lower(:oldName)")
    int renameBrand(@org.springframework.data.repository.query.Param("oldName") String oldName,
            @org.springframework.data.repository.query.Param("newName") String newName);
    Page<Product> findByActiveTrueAndStockLessThanEqualOrderByStockAscIdAsc(int stock, Pageable pageable);
    java.util.Optional<Product> findByIdAndActiveTrue(long id);

    @Query("select p from Product p join fetch p.category c left join c.parent parent where p.active=true and c.active=true "
            + "and (:category is null or lower(c.name)=lower(:category) or lower(parent.name)=lower(:category))")
    java.util.List<Product> findActiveProductsForFacets(@Param("category") String category);

    @Query("select p from Product p join fetch p.category c where p.id in :ids and p.active = true and c.active = true")
    java.util.List<Product> findActiveCatalogByIds(@Param("ids") java.util.Collection<Long> ids);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Product p join fetch p.category where p.id = :id")
    java.util.Optional<Product> findByIdForCheckoutUpdate(@Param("id") long id);

    @Modifying
    @Transactional
    @Query("update Product p set p.stock = p.stock - :quantity where p.id = :id and p.stock >= :quantity")
    int reserveStock(@Param("id") long id, @Param("quantity") int quantity);

    @Modifying
    @Transactional
    @Query("update Product p set p.stock = p.stock + :quantity where p.id = :id")
    int releaseStock(@Param("id") long id, @Param("quantity") int quantity);

    @Query(value = "select p from Product p join fetch p.category c left join c.parent parent "
            + "where p.active = true and c.active = true "
            + "and (:category is null or lower(c.name) = lower(:category) or lower(parent.name) = lower(:category)) "
            + "and (:minPrice is null or p.price >= :minPrice) and (:maxPrice is null or p.price <= :maxPrice) "
            + "and (:inStock = false or p.stock > 0) "
            + "and (:brand is null or lower(p.brand) = lower(:brand)) "
            + "and (:offers = false or p.originalPrice > p.price) "
            + "and (:minDiscount is null or p.originalPrice is not null and p.originalPrice > p.price and (100 * (p.originalPrice - p.price) / p.originalPrice) >= :minDiscount) "
            + "and (:minRating is null or (select coalesce(avg(r.rating),0) from ProductReview r where r.product.id=p.id and r.visible=true) >= :minRating) "
            + "and (:variantToken is null or exists (select v.id from ProductVariant v where v.product.id=p.id and v.active=true and lower(v.optionValues) like lower(concat('%', :variantToken, '%')))) "
            + "and (:attributeToken is null and :variantAttributeToken is null or :attributeToken is not null and locate(:attributeToken,lower(coalesce(p.attributeValues,''))) > 0 "
            + "or :variantAttributeToken is not null and exists (select va.id from ProductVariant va where va.product.id=p.id and va.active=true and locate(:variantAttributeToken,lower(va.optionValues)) > 0)) "
            + "and (:search is null or lower(p.name) like lower(concat('%', :search, '%')) "
            + "or lower(p.description) like lower(concat('%', :search, '%')) "
            + "or lower(c.name) like lower(concat('%', :search, '%')) "
            + "or lower(parent.name) like lower(concat('%', :search, '%')))",
            countQuery = "select count(p) from Product p join p.category c left join c.parent parent "
                    + "where p.active = true and c.active = true "
                    + "and (:category is null or lower(c.name) = lower(:category) or lower(parent.name) = lower(:category)) "
                    + "and (:minPrice is null or p.price >= :minPrice) and (:maxPrice is null or p.price <= :maxPrice) "
                    + "and (:inStock = false or p.stock > 0) "
                    + "and (:brand is null or lower(p.brand) = lower(:brand)) "
                    + "and (:offers = false or p.originalPrice > p.price) "
                    + "and (:minDiscount is null or p.originalPrice is not null and p.originalPrice > p.price and (100 * (p.originalPrice - p.price) / p.originalPrice) >= :minDiscount) "
                    + "and (:minRating is null or (select coalesce(avg(r.rating),0) from ProductReview r where r.product.id=p.id and r.visible=true) >= :minRating) "
                    + "and (:variantToken is null or exists (select v.id from ProductVariant v where v.product.id=p.id and v.active=true and lower(v.optionValues) like lower(concat('%', :variantToken, '%')))) "
                    + "and (:attributeToken is null and :variantAttributeToken is null or :attributeToken is not null and locate(:attributeToken,lower(coalesce(p.attributeValues,''))) > 0 "
                    + "or :variantAttributeToken is not null and exists (select va.id from ProductVariant va where va.product.id=p.id and va.active=true and locate(:variantAttributeToken,lower(va.optionValues)) > 0)) "
                    + "and (:search is null or lower(p.name) like lower(concat('%', :search, '%')) "
                    + "or lower(p.description) like lower(concat('%', :search, '%')) "
                    + "or lower(c.name) like lower(concat('%', :search, '%')) "
                    + "or lower(parent.name) like lower(concat('%', :search, '%')))")
    Page<Product> findActiveCatalog(@Param("category") String category,
            @Param("minPrice") java.math.BigDecimal minPrice, @Param("maxPrice") java.math.BigDecimal maxPrice,
            @Param("inStock") boolean inStock, @Param("search") String search, @Param("brand") String brand,
            @Param("offers") boolean offers, @Param("minRating") Double minRating,
            @Param("minDiscount") Integer minDiscount, @Param("variantToken") String variantToken,
            @Param("attributeToken") String attributeToken,@Param("variantAttributeToken") String variantAttributeToken, Pageable pageable);
}
