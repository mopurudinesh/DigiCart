package com.digicart.catalog.product.dto;

import java.util.List;

public record ProductImageSearchResponse(List<Match> matches, boolean indexReady) {
    public record Match(CatalogProductResponse product, int similarityPercent) { }
}
