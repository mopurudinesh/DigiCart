package com.digicart.catalog.product.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.digicart.catalog.product.entity.ProductImage;

public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {
    List<ProductImage> findAllByProduct_IdOrderByDisplayOrderAscIdAsc(long productId);
    void deleteAllByProduct_Id(long productId);
    interface ProductImageRow {
        Long getProductId();
        String getImageUrl();
    }

    interface SearchImageRow {
        Long getImageId();
        Long getProductId();
        String getImageUrl();
    }

    @Query("select image.product.id as productId, image.imageUrl as imageUrl "
            + "from ProductImage image where image.product.id in :productIds "
            + "order by image.displayOrder asc, image.id asc")
    List<ProductImageRow> findCatalogImageUrls(@Param("productIds") Collection<Long> productIds);

    @Query("select image.id as imageId, image.product.id as productId, image.imageUrl as imageUrl "
            + "from ProductImage image where image.product.active = true and image.product.category.active = true "
            + "order by image.product.id asc, image.displayOrder asc, image.id asc")
    List<SearchImageRow> findAllActiveCatalogImagesForSearch();
}
