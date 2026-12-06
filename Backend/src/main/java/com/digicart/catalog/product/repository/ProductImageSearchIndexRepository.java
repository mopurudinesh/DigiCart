package com.digicart.catalog.product.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.digicart.catalog.product.entity.ProductImageSearchIndex;

public interface ProductImageSearchIndexRepository extends JpaRepository<ProductImageSearchIndex, Long> {
    interface HashRow {
        Long getProductId();
        String getPerceptualHash();
    }

    @Query("select index.productId as productId, index.perceptualHash as perceptualHash "
            + "from ProductImageSearchIndex index where index.status = 'INDEXED' and index.perceptualHash is not null")
    List<HashRow> findIndexedHashes();

    java.util.Optional<ProductImageSearchIndex> findByProductImageId(Long productImageId);
}
