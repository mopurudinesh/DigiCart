package com.digicart.catalog.review.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ProductReviewResponse(long id, String reviewerName, int rating,
                                    String reviewText, LocalDateTime createdAt, boolean mine,
                                    boolean verifiedPurchase, List<String> mediaUrls) { }
