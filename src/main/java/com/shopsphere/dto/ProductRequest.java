package com.shopsphere.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductRequest(@NotBlank @Size(max = 160) String name, @Size(max = 2000) String description,
        @NotNull @DecimalMin("0.01") BigDecimal price, @NotNull @Min(0) Integer stock, Long categoryId) {
}
