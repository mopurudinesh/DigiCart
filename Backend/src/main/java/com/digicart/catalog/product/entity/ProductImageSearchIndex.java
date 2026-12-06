package com.digicart.catalog.product.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "product_image_search_index")
public class ProductImageSearchIndex {
    @Id
    @Column(name = "product_image_id")
    private Long productImageId;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "perceptual_hash", length = 16)
    private String perceptualHash;

    @Column(nullable = false, length = 16)
    private String status;

    @Column(name = "attempted_at", nullable = false)
    private LocalDateTime attemptedAt;

    protected ProductImageSearchIndex() { }

    public ProductImageSearchIndex(Long productImageId, Long productId, String perceptualHash,
            String status, LocalDateTime attemptedAt) {
        this.productImageId = productImageId;
        this.productId = productId;
        this.perceptualHash = perceptualHash;
        this.status = status;
        this.attemptedAt = attemptedAt;
    }

    public Long getProductImageId() { return productImageId; }
    public Long getProductId() { return productId; }
    public String getPerceptualHash() { return perceptualHash; }
    public String getStatus() { return status; }
    public LocalDateTime getAttemptedAt() { return attemptedAt; }
}
