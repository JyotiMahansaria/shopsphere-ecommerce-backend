
package com.shopsphere.service;

import com.shopsphere.entity.*;
import com.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.repository.CartRepository;
import com.shopsphere.repository.OrderRepository;
import com.shopsphere.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CartRepository cartRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private OrderService orderService;

    private User user;
    private Product product;
    private Cart cart;
    private CartItem cartItem;
    private Order order;

    private final String email = "test@example.com";

    @BeforeEach
    void setUp() {

        user = new User(
                "Test Customer",
                email,
                "encodedPassword",
                Role.CUSTOMER
        );
        ReflectionTestUtils.setField(user, "id", 1L);

        product = new Product(
                "Laptop",
                "Test laptop",
                new BigDecimal("50000.00"),
                10,
                null
        );
        ReflectionTestUtils.setField(product, "id", 1L);

        cart = new Cart(user);

        cartItem = new CartItem(cart, product, 2);
        cart.getItems().add(cartItem);

        order = new Order(user, new BigDecimal("100000.00"));
        ReflectionTestUtils.setField(order, "id", 1L);

        OrderItem orderItem = new OrderItem(
                order,
                product,
                2,
                new BigDecimal("50000.00")
        );
        order.getItems().add(orderItem);
    }

    // 1. Place order successfully

    @Test
    void placeOrderShouldCreateOrderAndDeductStock() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(cartRepository.findByUserId(1L))
                .thenReturn(Optional.of(cart));

        when(orderRepository.save(any(Order.class)))
        .thenAnswer(invocation -> {
            Order savedOrder = invocation.getArgument(0);
            ReflectionTestUtils.setField(savedOrder, "id", 1L);
            return savedOrder;
        });

        var response = orderService.placeOrder(email);

        assertNotNull(response);
        assertEquals(1L, response.orderId());
        assertEquals(new BigDecimal("100000.00"), response.totalAmount());

        assertEquals(8, product.getStock());
        assertTrue(cart.getItems().isEmpty());

        verify(orderRepository).save(any(Order.class));
    }

    // 2. Reject order when user does not exist

    @Test
    void placeOrderShouldThrowWhenUserDoesNotExist() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.placeOrder(email)
        );

        verify(cartRepository, never()).findByUserId(anyLong());
        verify(orderRepository, never()).save(any(Order.class));
    }

    // 3. Reject order when cart does not exist

    @Test
    void placeOrderShouldThrowWhenCartDoesNotExist() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(cartRepository.findByUserId(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.placeOrder(email)
        );

        verify(orderRepository, never()).save(any(Order.class));
    }

    // 4. Reject order when cart is empty

    @Test
    void placeOrderShouldThrowWhenCartIsEmpty() {

        cart.getItems().clear();

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(cartRepository.findByUserId(1L))
                .thenReturn(Optional.of(cart));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> orderService.placeOrder(email)
        );

        assertEquals(
                "Cannot place order with an empty cart",
                exception.getMessage()
        );

        verify(orderRepository, never()).save(any(Order.class));
    }

    // 5. Reject order when stock is insufficient

    @Test
    void placeOrderShouldThrowWhenStockIsInsufficient() {

        product.setStock(1);

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(cartRepository.findByUserId(1L))
                .thenReturn(Optional.of(cart));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> orderService.placeOrder(email)
        );

        assertTrue(exception.getMessage().contains("Insufficient stock"));
        assertEquals(1, product.getStock());

        verify(orderRepository, never()).save(any(Order.class));
    }

    // 6. Get order history

    @Test
    void getOrderHistoryShouldReturnCustomerOrders() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByUserIdOrderByOrderDateDesc(1L))
                .thenReturn(List.of(order));

        var responses = orderService.getOrderHistory(email);

        assertEquals(1, responses.size());
        assertEquals(1L, responses.get(0).orderId());
        assertEquals(
                new BigDecimal("100000.00"),
                responses.get(0).totalAmount()
        );

        verify(orderRepository)
                .findByUserIdOrderByOrderDateDesc(1L);
    }

    // 7. Get empty order history

    @Test
    void getOrderHistoryShouldReturnEmptyListWhenNoOrdersExist() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByUserIdOrderByOrderDateDesc(1L))
                .thenReturn(List.of());

        var responses = orderService.getOrderHistory(email);

        assertTrue(responses.isEmpty());
    }

    // 8. Get order details

    @Test
    void getOrderDetailsShouldReturnOrderDetails() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(order));

        var response = orderService.getOrderDetails(email, 1L);

        assertNotNull(response);
        assertEquals(1L, response.orderId());
        assertEquals(
                new BigDecimal("100000.00"),
                response.totalAmount()
        );
        assertEquals(1, response.items().size());
    }

    // 9. Reject order details when order does not exist or belongs to another user

    @Test
    void getOrderDetailsShouldThrowWhenOrderDoesNotBelongToUser() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.getOrderDetails(email, 1L)
        );
    }

    // 10. Update PLACED order to CONFIRMED

    @Test
    void updateOrderStatusShouldConfirmPlacedOrder() {

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = orderService.updateOrderStatus(
                1L,
                OrderStatus.CONFIRMED
        );

        assertEquals(OrderStatus.CONFIRMED, response.status());
        verify(orderRepository).save(order);
    }

    // 11. Update CONFIRMED order to SHIPPED

    @Test
    void updateOrderStatusShouldShipConfirmedOrder() {

        order.setStatus(OrderStatus.CONFIRMED);

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = orderService.updateOrderStatus(
                1L,
                OrderStatus.SHIPPED
        );

        assertEquals(OrderStatus.SHIPPED, response.status());
    }

    // 12. Update SHIPPED order to DELIVERED

    @Test
    void updateOrderStatusShouldDeliverShippedOrder() {

        order.setStatus(OrderStatus.SHIPPED);

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = orderService.updateOrderStatus(
                1L,
                OrderStatus.DELIVERED
        );

        assertEquals(OrderStatus.DELIVERED, response.status());
    }

    // 13. Reject invalid status transition

    @Test
    void updateOrderStatusShouldRejectInvalidTransition() {

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.updateOrderStatus(
                        1L,
                        OrderStatus.SHIPPED
                )
        );

        verify(orderRepository, never()).save(any(Order.class));
    }

    // 14. Reject update when order does not exist

    @Test
    void updateOrderStatusShouldThrowWhenOrderDoesNotExist() {

        when(orderRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.updateOrderStatus(
                        1L,
                        OrderStatus.CONFIRMED
                )
        );
    }

    // 15. Cancel order and restore stock

    @Test
    void cancelOrderShouldRestoreStockAndCreateRefund() {

        product.setStock(8);

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(order));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = orderService.cancelOrder(email, 1L);

        assertEquals(OrderStatus.CANCELLED, response.status());
        assertEquals(10, product.getStock());

        assertNotNull(order.getRefund());
        assertEquals(
                new BigDecimal("100000.00"),
                order.getRefund().getRefundAmount()
        );
        assertEquals(RefundStatus.PENDING, order.getRefund().getStatus());
    }

    // 16. Reject cancellation of shipped order

    @Test
    void cancelOrderShouldRejectShippedOrder() {

        order.setStatus(OrderStatus.SHIPPED);

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(order));

        assertThrows(
                IllegalArgumentException.class,
                () -> orderService.cancelOrder(email, 1L)
        );

        verify(orderRepository, never()).save(any(Order.class));
    }

    // 17. Reject cancellation when order does not belong to customer

    @Test
    void cancelOrderShouldThrowWhenOrderDoesNotBelongToUser() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.cancelOrder(email, 1L)
        );
    }

    // 18. Cancel order through admin status update

    @Test
    void updateOrderStatusShouldCancelOrderAndCreateRefund() {

        when(orderRepository.findById(1L))
                .thenReturn(Optional.of(order));

        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = orderService.updateOrderStatus(
                1L,
                OrderStatus.CANCELLED
        );

        assertEquals(OrderStatus.CANCELLED, response.status());
        assertNotNull(order.getRefund());
        assertEquals(RefundStatus.PENDING, order.getRefund().getStatus());
    }
}
