package com.shopsphere.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.shopsphere.dto.RefundResponse;
import com.shopsphere.entity.Order;
import com.shopsphere.entity.Refund;
import com.shopsphere.entity.RefundStatus;
import com.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.repository.OrderRepository;
import com.shopsphere.repository.RefundRepository;
import com.shopsphere.repository.UserRepository;

@Service
public class RefundService {

    private final RefundRepository refundRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public RefundService(
            RefundRepository refundRepository,
            OrderRepository orderRepository,
            UserRepository userRepository) {
        this.refundRepository = refundRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    // Customer: View refund details for their own order
    @Transactional(readOnly = true)
    public RefundResponse getRefundByOrderId(String email, Long orderId) {

        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Order order = orderRepository.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));

        Refund refund = refundRepository.findByOrderId(order.getId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Refund not found for order id: " + orderId));

        return toRefundResponse(refund);
    }

    // Admin: Update refund processing status
    @Transactional
    public RefundResponse updateRefundStatus(Long refundId, RefundStatus newStatus) {

        Refund refund = refundRepository.findById(refundId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Refund not found with id: " + refundId));

        RefundStatus currentStatus = refund.getStatus();

        boolean validTransition = switch (currentStatus) {
            case PENDING -> newStatus == RefundStatus.PROCESSING
                    || newStatus == RefundStatus.FAILED;

            case PROCESSING -> newStatus == RefundStatus.COMPLETED
                    || newStatus == RefundStatus.FAILED;

            case COMPLETED, FAILED -> false;
        };

        if (!validTransition) {
            throw new IllegalArgumentException(
                    "Invalid refund status transition from "
                            + currentStatus + " to " + newStatus);
        }

        refund.setStatus(newStatus);

        if (newStatus == RefundStatus.COMPLETED) {
            refund.setCompletedDate(java.time.LocalDateTime.now());
        }

        Refund savedRefund = refundRepository.save(refund);

        return toRefundResponse(savedRefund);
    }

    private RefundResponse toRefundResponse(Refund refund) {
        return new RefundResponse(
                refund.getId(),
                refund.getOrder().getId(),
                refund.getRefundAmount(),
                refund.getStatus(),
                refund.getRefundDate(),
                refund.getCompletedDate()
        );
    }
}