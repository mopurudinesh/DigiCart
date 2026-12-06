package com.digicart.cart.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Max;

public record CartAddRequest(@NotNull @Positive Long productId, @Positive Long variantId,
        @Positive @Max(100) Integer quantity) { }
