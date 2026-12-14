
package com.shopsphere.controller;

import com.shopsphere.dto.OrderResponse;
import com.shopsphere.service.OrderService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Place an order using the customer's cart
    @PostMapping("/checkout")
    public ResponseEntity<OrderResponse> placeOrder(
            @RequestParam Long userId) {

        OrderResponse response = orderService.placeOrder(userId);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get customer's order history
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getOrderHistory(
            @RequestParam Long userId) {

        return ResponseEntity.ok(
                orderService.getOrderHistory(userId));
    }

    // Get details of a particular order
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponse> getOrderDetails(
            @PathVariable Long orderId,
            @RequestParam Long userId) {

        return ResponseEntity.ok(
                orderService.getOrderDetails(userId, orderId));
    }
}