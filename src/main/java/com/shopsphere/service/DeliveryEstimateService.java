
package com.shopsphere.service;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

import com.shopsphere.dto.DeliveryEstimateResponse;
import com.shopsphere.dto.FakeStoreProductResponse;

@Service
public class DeliveryEstimateService {

    private static final int ESTIMATED_DELIVERY_DAYS = 4;

    private final FakeStoreProductService fakeStoreProductService;

    public DeliveryEstimateService(
            FakeStoreProductService fakeStoreProductService) {
        this.fakeStoreProductService = fakeStoreProductService;
    }

    public DeliveryEstimateResponse estimateDelivery(
            Long productId, String pincode) {

        if (productId == null || productId <= 0) {
            throw new IllegalArgumentException(
                    "Product ID must be a positive number");
        }

        if (pincode == null || !pincode.matches("\\d{6}")) {
            throw new IllegalArgumentException(
                    "Please provide a valid 6-digit delivery pincode");
        }

        FakeStoreProductResponse product =
                fakeStoreProductService.getProductById(productId);

        if (product == null) {
            throw new IllegalArgumentException(
                    "Product details could not be retrieved");
        }

        LocalDate estimatedDeliveryDate =
                LocalDate.now().plusDays(ESTIMATED_DELIVERY_DAYS);

        return new DeliveryEstimateResponse(
                product.id(),
                product.title(),
                product.price(),
                pincode,
                ESTIMATED_DELIVERY_DAYS,
                estimatedDeliveryDate,
                "Delivery estimate calculated successfully");
    }
}
