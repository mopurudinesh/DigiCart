package com.digicart.cart.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record CartUpdateRequest(@NotNull @Positive Long productId,
                                @NotNull @PositiveOrZero Integer quantity,
                                @Positive Long variantId) { }
