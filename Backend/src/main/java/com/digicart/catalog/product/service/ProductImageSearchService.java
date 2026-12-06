package com.digicart.catalog.product.service;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.digicart.catalog.product.dto.CatalogProductResponse;
import com.digicart.catalog.product.dto.ProductImageSearchResponse;
import com.digicart.catalog.product.repository.ProductImageSearchIndexRepository;

@Service
public class ProductImageSearchService {
    private static final int MAX_HAMMING_DISTANCE = 26;
    private static final int MAX_RESULTS = 24;
    private final ProductImageSearchIndexRepository index;
    private final ProductCatalogService catalog;
    private final ProductPerceptualHash hasher;

    public ProductImageSearchService(ProductImageSearchIndexRepository index, ProductCatalogService catalog,
            ProductPerceptualHash hasher) {
        this.index = index;
        this.catalog = catalog;
        this.hasher = hasher;
    }

    @Transactional(readOnly = true)
    public ProductImageSearchResponse search(byte[] imageBytes) {
        String uploadedHash = hasher.fromBytes(imageBytes);
        List<ProductImageSearchIndexRepository.HashRow> indexed = index.findIndexedHashes();
        if (indexed.isEmpty()) return new ProductImageSearchResponse(List.of(), false);

        Map<Long, Integer> bestDistanceByProduct = indexed.stream()
                .map(row -> Map.entry(row.getProductId(), ProductPerceptualHash.hammingDistance(uploadedHash, row.getPerceptualHash())))
                .filter(entry -> entry.getValue() <= MAX_HAMMING_DISTANCE)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, Math::min, LinkedHashMap::new));
        List<Long> orderedIds = bestDistanceByProduct.entrySet().stream()
                .sorted(Map.Entry.<Long, Integer>comparingByValue().thenComparing(Map.Entry.comparingByKey()))
                .limit(MAX_RESULTS).map(Map.Entry::getKey).toList();
        Map<Long, CatalogProductResponse> productsById = catalog.getActiveProductsByIds(orderedIds).stream()
                .collect(Collectors.toMap(CatalogProductResponse::id, product -> product));
        List<ProductImageSearchResponse.Match> matches = orderedIds.stream().filter(productsById::containsKey)
                .map(id -> new ProductImageSearchResponse.Match(productsById.get(id),
                        Math.max(0, 100 - (bestDistanceByProduct.get(id) * 100 / 64))))
                .toList();
        return new ProductImageSearchResponse(matches, true);
    }
}
