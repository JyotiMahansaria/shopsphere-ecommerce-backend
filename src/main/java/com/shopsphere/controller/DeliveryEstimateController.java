
package com.shopsphere.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.shopsphere.dto.DeliveryEstimateResponse;
import com.shopsphere.service.DeliveryEstimateService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/delivery")
@SecurityRequirement(name = "Bearer Authentication")
public class DeliveryEstimateController {

    private final DeliveryEstimateService deliveryEstimateService;

    public DeliveryEstimateController(
            DeliveryEstimateService deliveryEstimateService) {
        this.deliveryEstimateService = deliveryEstimateService;
    }

    @GetMapping("/estimate")
    public ResponseEntity<DeliveryEstimateResponse> estimateDelivery(
            @RequestParam Long productId,
            @RequestParam String pincode) {

        DeliveryEstimateResponse response =
                deliveryEstimateService.estimateDelivery(productId, pincode);

        return ResponseEntity.ok(response);
    }
}
