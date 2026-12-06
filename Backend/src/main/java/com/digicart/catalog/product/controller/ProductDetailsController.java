package com.digicart.catalog.product.controller;

import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.digicart.auth.security.AuthenticatedUser;
import com.digicart.catalog.product.dto.ProductDetailsResponse;
import com.digicart.catalog.review.dto.ProductReviewResponse;
import com.digicart.catalog.review.dto.ReviewPageResponse;
import com.digicart.catalog.review.dto.ReviewRequest;
import com.digicart.catalog.review.service.ProductReviewService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

@RestController
@RequestMapping("/api/products")
@Validated
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
public class ProductDetailsController {
    private final ProductReviewService catalog;

    public ProductDetailsController(ProductReviewService catalog) { this.catalog = catalog; }

    @GetMapping("/{productId}")
    public ProductDetailsResponse getProduct(@PathVariable @Positive long productId) {
        return catalog.getProduct(productId);
    }

    @GetMapping("/{productId}/reviews")
    public ReviewPageResponse getReviews(@PathVariable @Positive long productId,
            @AuthenticationPrincipal AuthenticatedUser customer,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return catalog.getReviews(productId, customer == null ? null : customer.id(), page, size);
    }

    @GetMapping("/{productId}/reviews/mine")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<ProductReviewResponse> getMyReview(@PathVariable @Positive long productId,
            @AuthenticationPrincipal AuthenticatedUser customer) {
        return catalog.getMyReview(productId, customer.id()).map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    @PostMapping("/{productId}/reviews")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ProductReviewResponse createReview(@PathVariable @Positive long productId,
            @AuthenticationPrincipal AuthenticatedUser customer,
            @Valid @RequestBody ReviewRequest request) {
        return catalog.create(productId, customer.id(), request);
    }

    @PutMapping("/{productId}/reviews/mine")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ProductReviewResponse updateMyReview(@PathVariable @Positive long productId,
            @AuthenticationPrincipal AuthenticatedUser customer,
            @Valid @RequestBody ReviewRequest request) {
        return catalog.update(productId, customer.id(), request);
    }
}
