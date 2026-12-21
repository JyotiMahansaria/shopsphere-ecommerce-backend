
package com.shopsphere.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.shopsphere.entity.RefundStatus;

public record RefundResponse(
        Long refundId,
        Long orderId,
        BigDecimal refundAmount,
        RefundStatus status,
        LocalDateTime refundDate,
        LocalDateTime completedDate) {
}
