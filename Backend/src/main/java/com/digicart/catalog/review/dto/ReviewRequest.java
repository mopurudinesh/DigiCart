package com.digicart.catalog.review.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public record ReviewRequest(@Min(1) @Max(5) int rating,
                            @NotBlank @Size(min = 5, max = 2000) String reviewText,
                            @Size(max=4) List<@NotBlank @Size(max=2048) String> mediaUrls) {
    public ReviewRequest(int rating, String reviewText) { this(rating, reviewText, List.of()); }
}
