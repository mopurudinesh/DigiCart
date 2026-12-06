package com.digicart.catalog.product.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record CatalogProductResponse(
        long id,
        String name,
        String brand,
        String description,
        BigDecimal price,
        BigDecimal originalPrice,
        String categoryName,
        List<String> imageUrls,
        boolean stockAvailable,
        double averageRating,
        long reviewCount,
        boolean hasVariants,
        Map<String, List<String>> variantOptions,
        Map<String, String> attributes) {
}
