
package com.shopsphere.dto;

import java.time.LocalDate;

public record DeliveryEstimateResponse(
        Long productId,
        String productName,
        Double productPrice,
        String deliveryPincode,
        Integer estimatedDeliveryDays,
        LocalDate estimatedDeliveryDate,
        String message) {
}
