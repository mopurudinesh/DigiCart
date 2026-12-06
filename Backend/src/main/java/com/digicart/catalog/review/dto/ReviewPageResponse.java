package com.digicart.catalog.review.dto;

import java.util.List;

public record ReviewPageResponse(List<ProductReviewResponse> items, int page, int size,
                                 long totalElements, int totalPages,
                                 double averageRating) { }
