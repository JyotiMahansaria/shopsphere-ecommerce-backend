package com.shopsphere.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import com.shopsphere.dto.RefundResponse;
import com.shopsphere.dto.RefundStatusUpdateRequest;
import com.shopsphere.service.RefundService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/refunds")
@SecurityRequirement(name = "Bearer Authentication")
public class RefundController {

    private final RefundService refundService;

    public RefundController(RefundService refundService) {
        this.refundService = refundService;
    }

    // Customer: View refund details for their own order
    @GetMapping("/orders/{orderId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<RefundResponse> getRefundByOrderId(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                refundService.getRefundByOrderId(
                        userDetails.getUsername(), orderId));
    }

    // Admin: Update refund status
    @PutMapping("/{refundId}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RefundResponse> updateRefundStatus(
            @PathVariable Long refundId,
            @Valid @RequestBody RefundStatusUpdateRequest request) {

        return ResponseEntity.ok(
                refundService.updateRefundStatus(
                        refundId, request.status()));
    }
}