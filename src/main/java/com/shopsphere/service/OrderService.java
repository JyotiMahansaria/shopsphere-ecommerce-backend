
package com.shopsphere.service;

import com.shopsphere.dto.OrderItemResponse;
import com.shopsphere.dto.OrderResponse;
import com.shopsphere.entity.*;
import com.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final UserRepository userRepository;

    public OrderService(
            OrderRepository orderRepository,
            CartRepository cartRepository,
            UserRepository userRepository) {

        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
    }

    private User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    @Transactional
    public OrderResponse placeOrder(String email) {

        User user = getUserByEmail(email);

        Long userId = user.getId();

        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        if (cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Cannot place order with an empty cart");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;

        // Validate stock and calculate total.
        for (CartItem cartItem : cart.getItems()) {

            Product product = cartItem.getProduct();

            if (product.getStock() < cartItem.getQuantity()) {
                throw new IllegalArgumentException(
                        "Insufficient stock for product: " + product.getName());
            }

            BigDecimal subtotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(cartItem.getQuantity()));

            totalAmount = totalAmount.add(subtotal);
        }

        // Create order.
        Order order = new Order(user, totalAmount);

        // Create order items and deduct stock.
        for (CartItem cartItem : cart.getItems()) {

            Product product = cartItem.getProduct();

            OrderItem orderItem = new OrderItem(
                    order,
                    product,
                    cartItem.getQuantity(),
                    product.getPrice());

            order.getItems().add(orderItem);

            product.setStock(product.getStock() - cartItem.getQuantity());
        }

        Order savedOrder = orderRepository.save(order);

        // Clear cart after successful order creation.
        cart.getItems().clear();

        return toOrderResponse(savedOrder);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrderHistory(String email) {

        User user = getUserByEmail(email);

        return orderRepository
                .findByUserIdOrderByOrderDateDesc(user.getId())
                .stream()
                .map(this::toOrderResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderDetails(String email, Long orderId) {

        User user = getUserByEmail(email);

        Order order = orderRepository
                .findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        return toOrderResponse(order);
    }

    private OrderResponse toOrderResponse(Order order) {

        List<OrderItemResponse> itemResponses = order.getItems().stream()
                .map(item -> new OrderItemResponse(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getUnitPrice().multiply(
                                BigDecimal.valueOf(item.getQuantity()))))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getUser().getId(),
                order.getOrderDate(),
                order.getStatus(),
                order.getTotalAmount(),
                itemResponses);
    }


    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, OrderStatus newStatus) {
    
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found with id: " + orderId));
    
        OrderStatus currentStatus = order.getStatus();
    
        boolean validTransition = switch (currentStatus) {
            case PLACED ->
                    newStatus == OrderStatus.CONFIRMED || newStatus == OrderStatus.CANCELLED;
    
            case CONFIRMED ->
                    newStatus == OrderStatus.SHIPPED || newStatus == OrderStatus.CANCELLED;
    
            case SHIPPED ->
                    newStatus == OrderStatus.DELIVERED;
    
            case DELIVERED, CANCELLED -> false;
        };
    
        if (!validTransition) {
            throw new IllegalArgumentException(
                    "Invalid order status transition from "
                            + currentStatus + " to " + newStatus);
        }
    
        // Handle cancellation.
        if (newStatus == OrderStatus.CANCELLED) {
    
            // Restore product stock.
            order.getItems().forEach(item -> {
                Product product = item.getProduct();
                product.setStock(product.getStock() + item.getQuantity());
            });
    
            // Create a refund record.
            Refund refund = new Refund(order, order.getTotalAmount());
    
            // Associate refund with order.
            order.setRefund(refund);
        }
    
        order.setStatus(newStatus);
    
        Order savedOrder = orderRepository.save(order);
    
        return toOrderResponse(savedOrder);
    }
    
    @Transactional
    public OrderResponse cancelOrder(String email, Long orderId) {

        User user = getUserByEmail(email);

        Order order = orderRepository.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        if (order.getStatus() != OrderStatus.PLACED
                && order.getStatus() != OrderStatus.CONFIRMED) {
            throw new IllegalArgumentException(
                    "Only PLACED or CONFIRMED orders can be cancelled");
        }

        order.getItems().forEach(item -> {
            Product product = item.getProduct();
            product.setStock(product.getStock() + item.getQuantity());
        });

        order.setStatus(OrderStatus.CANCELLED);

        Refund refund = new Refund(order, order.getTotalAmount());
        order.setRefund(refund);

        Order savedOrder = orderRepository.save(order);

        return toOrderResponse(savedOrder);
    }
        
}
