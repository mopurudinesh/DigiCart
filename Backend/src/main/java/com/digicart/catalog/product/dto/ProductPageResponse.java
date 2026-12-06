package com.digicart.catalog.product.dto;

import java.util.List;

public record ProductPageResponse(
        List<CatalogProductResponse> items,
        int page,
        int size,
        long totalElements,
        int totalPages) {
}
