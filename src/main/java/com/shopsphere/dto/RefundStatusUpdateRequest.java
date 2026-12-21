package com.shopsphere.dto;

import com.shopsphere.entity.RefundStatus;
import jakarta.validation.constraints.NotNull;

public record RefundStatusUpdateRequest(
        @NotNull(message = "Refund status is required")
        RefundStatus status
) {
}