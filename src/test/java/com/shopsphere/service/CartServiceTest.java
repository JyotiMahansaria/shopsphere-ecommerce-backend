
package com.shopsphere.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.shopsphere.entity.Cart;
import com.shopsphere.entity.CartItem;
import com.shopsphere.entity.Product;
import com.shopsphere.entity.Role;
import com.shopsphere.entity.User;
import com.shopsphere.repository.CartItemRepository;
import com.shopsphere.repository.CartRepository;
import com.shopsphere.repository.ProductRepository;
import com.shopsphere.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartRepository cartRepository;

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CartService cartService;

    private User user;
    private Product product;
    private Cart cart;
    private CartItem cartItem;

    @BeforeEach
    void setUp() {
        user = new User("Test Customer", "test@example.com", "encodedPassword", Role.CUSTOMER);

        // Assign IDs because entity constructors do not set generated IDs.
        org.springframework.test.util.ReflectionTestUtils.setField(user, "id", 1L);

        product = new Product(
                "Laptop",
                "Test laptop",
                new BigDecimal("50000.00"),
                10,
                null);

        org.springframework.test.util.ReflectionTestUtils.setField(product, "id", 101L);

        cart = new Cart(user);
        org.springframework.test.util.ReflectionTestUtils.setField(cart, "id", 1L);

        cartItem = new CartItem(cart, product, 2);
        org.springframework.test.util.ReflectionTestUtils.setField(cartItem, "id", 1L);

        cart.getItems().add(cartItem);
    }

    @Test
    void addProductShouldCreateNewCart() {
        cart.getItems().clear();
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(productRepository.findById(101L)).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.empty());
        when(cartRepository.save(any(Cart.class))).thenReturn(cart);
        when(cartItemRepository.findByCartIdAndProductId(1L, 101L))
                .thenReturn(Optional.empty());

        var response = cartService.addProduct("test@example.com", 101L, 2);

        assertNotNull(response);
        assertEquals(1L, response.cartId());
        assertEquals(1L, response.userId());
        assertEquals(1, response.items().size());
        assertEquals(new BigDecimal("100000.00"), response.totalAmount());

        verify(cartRepository).save(any(Cart.class));
        verify(cartItemRepository).save(any(CartItem.class));
    }

    @Test
    void addProductShouldIncreaseExistingItemQuantity() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(productRepository.findById(101L)).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartIdAndProductId(1L, 101L))
                .thenReturn(Optional.of(cartItem));

        var response = cartService.addProduct("test@example.com", 101L, 3);

        assertEquals(5, cartItem.getQuantity());
        assertEquals(1, response.items().size());
        assertEquals(5, response.items().get(0).quantity());
        assertEquals(new BigDecimal("250000.00"), response.totalAmount());

        verify(cartItemRepository).save(cartItem);
    }

    @Test
    void addProductShouldRejectZeroQuantity() {
        assertThrows(IllegalArgumentException.class,
                () -> cartService.addProduct("test@example.com", 101L, 0));

        verifyNoInteractions(userRepository, productRepository, cartRepository);
    }

    @Test
    void addProductShouldRejectNegativeQuantity() {
        assertThrows(IllegalArgumentException.class,
                () -> cartService.addProduct("test@example.com", 101L, -1));

        verifyNoInteractions(userRepository, productRepository, cartRepository);
    }

    @Test
    void addProductShouldRejectNullQuantity() {
        assertThrows(IllegalArgumentException.class,
                () -> cartService.addProduct("test@example.com", 101L, null));

        verifyNoInteractions(userRepository, productRepository, cartRepository);
    }

    @Test
    void addProductShouldRejectInsufficientStock() {
        product.setStock(3);

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(productRepository.findById(101L)).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findByCartIdAndProductId(1L, 101L))
                .thenReturn(Optional.of(cartItem));

        assertThrows(IllegalArgumentException.class,
                () -> cartService.addProduct("test@example.com", 101L, 2));

        verify(cartItemRepository, never()).save(any(CartItem.class));
    }

    @Test
    void getCartShouldReturnCartDetailsAndTotal() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));

        var response = cartService.getCart("test@example.com");

        assertNotNull(response);
        assertEquals(1L, response.cartId());
        assertEquals(1, response.items().size());
        assertEquals("Laptop", response.items().get(0).productName());
        assertEquals(2, response.items().get(0).quantity());
        assertEquals(new BigDecimal("100000.00"), response.totalAmount());
    }

    @Test
    void getCartShouldThrowWhenCartDoesNotExist() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> cartService.getCart("test@example.com"));
    }

    @Test
    void updateQuantityShouldUpdateItemQuantity() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findById(1L)).thenReturn(Optional.of(cartItem));

        var response = cartService.updateQuantity("test@example.com", 1L, 4);

        assertEquals(4, cartItem.getQuantity());
        assertEquals(new BigDecimal("200000.00"), response.totalAmount());
    }

    @Test
    void updateQuantityShouldRejectItemBelongingToAnotherCart() {
        User anotherUser = new User("Another Customer", "another@example.com", "password", Role.CUSTOMER);
        org.springframework.test.util.ReflectionTestUtils.setField(anotherUser, "id", 2L);

        Cart anotherCart = new Cart(anotherUser);
        org.springframework.test.util.ReflectionTestUtils.setField(anotherCart, "id", 2L);

        CartItem anotherCartItem = new CartItem(anotherCart, product, 1);
        org.springframework.test.util.ReflectionTestUtils.setField(anotherCartItem, "id", 2L);

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findById(2L)).thenReturn(Optional.of(anotherCartItem));

        assertThrows(IllegalArgumentException.class,
                () -> cartService.updateQuantity("test@example.com", 2L, 2));
    }

    @Test
    void removeItemShouldRemoveItemFromCart() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));
        when(cartItemRepository.findById(1L)).thenReturn(Optional.of(cartItem));

        var response = cartService.removeItem("test@example.com", 1L);

        assertTrue(cart.getItems().isEmpty());
        assertTrue(response.items().isEmpty());
        assertEquals(BigDecimal.ZERO, response.totalAmount());
    }

    @Test
    void clearCartShouldRemoveAllItems() {
        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(cart));

        var response = cartService.clearCart("test@example.com");

        assertTrue(cart.getItems().isEmpty());
        assertTrue(response.items().isEmpty());
        assertEquals(BigDecimal.ZERO, response.totalAmount());
    }
}
