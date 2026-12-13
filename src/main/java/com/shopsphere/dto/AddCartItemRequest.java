package com.shopsphere.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record AddCartItemRequest(
        @NotNull Long userId,
        @NotNull Long productId,
        @NotNull @Positive Integer quantity
) {
}