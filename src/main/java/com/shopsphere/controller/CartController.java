
package com.shopsphere.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.shopsphere.dto.AddCartItemRequest;
import com.shopsphere.dto.CartResponse;
import com.shopsphere.dto.UpdateCartItemRequest;
import com.shopsphere.service.CartService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cart")
@SecurityRequirement(name = "Bearer Authentication")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // Add a product to the logged-in customer's cart
    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping("/items")
    public ResponseEntity<CartResponse> addProduct(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody AddCartItemRequest request) {

        CartResponse response = cartService.addProduct(
                userDetails.getUsername(),
                request.productId(),
                request.quantity());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get the logged-in customer's cart
    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping
    public ResponseEntity<CartResponse> getCart(
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(cartService.getCart(userDetails.getUsername()));
    }

    // Update cart item quantity
    @PreAuthorize("hasRole('CUSTOMER')")
    @PutMapping("/items/{itemId}")
    public ResponseEntity<CartResponse> updateQuantity(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long itemId,
            @Valid @RequestBody UpdateCartItemRequest request) {

        return ResponseEntity.ok(
                cartService.updateQuantity(
                        userDetails.getUsername(),
                        itemId,
                        request.quantity()));
    }

    // Remove one item from the logged-in customer's cart
    @PreAuthorize("hasRole('CUSTOMER')")
    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<CartResponse> removeItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long itemId) {

        return ResponseEntity.ok(
                cartService.removeItem(userDetails.getUsername(), itemId));
    }

    // Clear the logged-in customer's cart
    @PreAuthorize("hasRole('CUSTOMER')")
    @DeleteMapping
    public ResponseEntity<CartResponse> clearCart(
            @AuthenticationPrincipal UserDetails userDetails) {

        return ResponseEntity.ok(cartService.clearCart(userDetails.getUsername()));
    }
}
