
package com.shopsphere.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopsphere.dto.CartItemResponse;
import com.shopsphere.dto.CartResponse;
import com.shopsphere.entity.Cart;
import com.shopsphere.entity.CartItem;
import com.shopsphere.entity.Product;
import com.shopsphere.entity.User;
import com.shopsphere.repository.CartItemRepository;
import com.shopsphere.repository.CartRepository;
import com.shopsphere.repository.ProductRepository;
import com.shopsphere.repository.UserRepository;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public CartService(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ProductRepository productRepository,
            UserRepository userRepository) {

        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public CartResponse addProduct(String email, Long productId, Integer quantity) {

        validateQuantity(quantity);

        User user = getUserByEmail(email);

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseGet(() -> cartRepository.save(new Cart(user)));

        CartItem cartItem = cartItemRepository
                .findByCartIdAndProductId(cart.getId(), productId)
                .orElse(null);

        int updatedQuantity = quantity;

        if (cartItem != null) {
            updatedQuantity += cartItem.getQuantity();
        }

        if (product.getStock() < updatedQuantity) {
            throw new IllegalArgumentException("Insufficient product stock");
        }

        if (cartItem != null) {
            cartItem.setQuantity(updatedQuantity);
        } else {
            cartItem = new CartItem(cart, product, quantity);
            cart.getItems().add(cartItem);
        }

        cartItemRepository.save(cartItem);

        return toCartResponse(cart);
    }

    @Transactional(readOnly = true)
    public CartResponse getCart(String email) {

        User user = getUserByEmail(email);

        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() -> new RuntimeException("Cart not found"));

        return toCartResponse(cart);
    }

    @Transactional
    public CartResponse updateQuantity(String email, Long itemId, Integer quantity) {

        validateQuantity(quantity);

        User user = getUserByEmail(email);
        Cart cart = getCartEntity(user.getId());

        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));

        if (!item.getCart().getId().equals(cart.getId())) {
            throw new IllegalArgumentException("Cart item does not belong to this user");
        }

        if (item.getProduct().getStock() < quantity) {
            throw new IllegalArgumentException("Insufficient product stock");
        }

        item.setQuantity(quantity);

        return toCartResponse(cart);
    }

    @Transactional
    public CartResponse removeItem(String email, Long itemId) {

        User user = getUserByEmail(email);
        Cart cart = getCartEntity(user.getId());

        CartItem item = cartItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));

        if (!item.getCart().getId().equals(cart.getId())) {
            throw new IllegalArgumentException("Cart item does not belong to this user");
        }

        cart.getItems().remove(item);

        return toCartResponse(cart);
    }

    @Transactional
    public CartResponse clearCart(String email) {

        User user = getUserByEmail(email);
        Cart cart = getCartEntity(user.getId());

        cart.getItems().clear();

        return toCartResponse(cart);
    }

    private User getUserByEmail(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    private Cart getCartEntity(Long userId) {

        return cartRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Cart not found"));
    }

    private void validateQuantity(Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero");
        }
    }

    private CartResponse toCartResponse(Cart cart) {

        List<CartItemResponse> itemResponses = cart.getItems()
                .stream()
                .map(this::toCartItemResponse)
                .toList();

        BigDecimal totalAmount = itemResponses.stream()
                .map(CartItemResponse::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponse(
                cart.getId(),
                cart.getUser().getId(),
                itemResponses,
                totalAmount);
    }

    private CartItemResponse toCartItemResponse(CartItem item) {

        Product product = item.getProduct();

        BigDecimal subtotal = product.getPrice()
                .multiply(BigDecimal.valueOf(item.getQuantity()));

        return new CartItemResponse(
                item.getId(),
                product.getId(),
                product.getName(),
                product.getPrice(),
                item.getQuantity(),
                subtotal);
    }
}
