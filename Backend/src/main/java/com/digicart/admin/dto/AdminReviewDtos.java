package com.digicart.admin.dto;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.constraints.NotNull;

public final class AdminReviewDtos {
    private AdminReviewDtos() { }

    public record ReviewView(long id, long productId, String productName, String customerName,
            int rating, String reviewText, boolean visible, LocalDateTime createdAt) { }
    public record ReviewPage(List<ReviewView> items, int page, int size, long totalElements, int totalPages) { }
    public record VisibilityRequest(@NotNull Boolean visible) { }
}
