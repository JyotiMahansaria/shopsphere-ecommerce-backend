
package com.shopsphere.controller;

import com.shopsphere.dto.AddCartItemRequest;
import com.shopsphere.dto.CartResponse;
import com.shopsphere.dto.UpdateCartItemRequest;
import com.shopsphere.service.CartService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // Add a product to the cart
    @PostMapping("/items")
    public ResponseEntity<CartResponse> addProduct(
            @Valid @RequestBody AddCartItemRequest request) {

        CartResponse response = cartService.addProduct(
                request.userId(),
                request.productId(),
                request.quantity()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get customer's cart
    @GetMapping
    public ResponseEntity<CartResponse> getCart(
            @RequestParam Long userId) {

        return ResponseEntity.ok(cartService.getCart(userId));
    }

    // Update cart item quantity
    @PutMapping("/items/{itemId}")
    public ResponseEntity<CartResponse> updateQuantity(
            @PathVariable Long itemId,
            @RequestParam Long userId,
            @Valid @RequestBody UpdateCartItemRequest request) {

        return ResponseEntity.ok(
                cartService.updateQuantity(
                        userId,
                        itemId,
                        request.quantity()
                )
        );
    }

    // Remove one item from cart
    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<CartResponse> removeItem(
            @PathVariable Long itemId,
            @RequestParam Long userId) {

        return ResponseEntity.ok(
                cartService.removeItem(userId, itemId)
        );
    }

    // Clear entire cart
    @DeleteMapping
    public ResponseEntity<CartResponse> clearCart(
            @RequestParam Long userId) {

        return ResponseEntity.ok(cartService.clearCart(userId));
    }
}