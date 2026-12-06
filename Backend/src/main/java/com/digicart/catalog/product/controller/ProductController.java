package com.digicart.catalog.product.controller;

import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.math.BigDecimal;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import com.digicart.catalog.product.dto.ProductImageSearchResponse;
import com.digicart.catalog.product.dto.ProductPageResponse;
import com.digicart.catalog.product.service.ProductCatalogService;
import com.digicart.catalog.product.service.ProductImageSearchService;

@RestController
@RequestMapping("/api/products")
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class ProductController {
    private final ProductCatalogService catalog;
    private final ProductImageSearchService imageSearch;

    public ProductController(ProductCatalogService catalog, ProductImageSearchService imageSearch) {
        this.catalog = catalog;
        this.imageSearch = imageSearch;
    }

    @GetMapping
    public ProductPageResponse getProducts(
            @RequestParam(required = false) String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "newest") String sort,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(defaultValue = "false") boolean inStock,
            @RequestParam(required = false) String brand,
            @RequestParam(defaultValue = "false") boolean offers,
            @RequestParam(required = false) Double minRating,
            @RequestParam(required = false) Integer minDiscount,
            @RequestParam(required = false) String optionName,
            @RequestParam(required = false) String optionValue,
            @RequestParam(required = false) String attributeKey,
            @RequestParam(required = false) String attributeValue,
            @RequestParam(required = false) String q) {
        return catalog.getActiveProducts(category, page, size, sort, minPrice, maxPrice, inStock, q, brand, offers, minRating, minDiscount, optionName, optionValue,attributeKey,attributeValue);
    }

    @GetMapping("/facets")
    public java.util.List<com.digicart.catalog.product.dto.ProductAttributeFacet> getAttributeFacets(
            @RequestParam(required=false) String category) { return catalog.getAttributeFacets(category); }

    @GetMapping("/best-sellers")
    public java.util.List<com.digicart.catalog.product.dto.CatalogProductResponse> getBestSellers(
            @RequestParam(defaultValue = "8") int limit) {
        return catalog.getBestSellers(limit);
    }

    @PostMapping(path = "/image-search", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ProductImageSearchResponse searchByImage(@RequestPart("image") MultipartFile image) throws java.io.IOException {
        if (image.isEmpty()) throw new IllegalArgumentException("Choose a product photo to search.");
        if (image.getSize() > 5L * 1024 * 1024) throw new IllegalArgumentException("Choose an image smaller than 5 MB.");
        return imageSearch.search(image.getBytes());
    }
}
