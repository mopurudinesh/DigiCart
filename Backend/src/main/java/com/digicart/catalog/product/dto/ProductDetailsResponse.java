package com.digicart.catalog.product.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record ProductDetailsResponse(long id, String name, String brand, String description,
        BigDecimal price, BigDecimal originalPrice, String categoryName, List<String> imageUrls, int stock,
        boolean stockAvailable, double averageRating, long reviewCount,List<ProductVariantResponse> variants,
        Map<String,String> attributes, String videoUrl) {
    public record ProductVariantResponse(long id,String label,Map<String,String> options,String description,
            BigDecimal price,int stock,String imageUrl) { }
}
