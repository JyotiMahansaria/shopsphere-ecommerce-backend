
package com.shopsphere.service;

import com.shopsphere.entity.*;
import com.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.repository.OrderRepository;
import com.shopsphere.repository.RefundRepository;
import com.shopsphere.repository.UserRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RefundServiceTest {

    @Mock
    private RefundRepository refundRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private RefundService refundService;

    private User user;
    private Order order;
    private Refund refund;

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

        order = new Order(
                user,
                new BigDecimal("100000.00")
        );
        ReflectionTestUtils.setField(order, "id", 1L);

        refund = new Refund(
                order,
                new BigDecimal("100000.00")
        );
        ReflectionTestUtils.setField(refund, "id", 1L);
    }

    // 1. Get refund details successfully

    @Test
    void getRefundByOrderIdShouldReturnRefundDetails() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(order));

        when(refundRepository.findByOrderId(1L))
                .thenReturn(Optional.of(refund));

        var response = refundService.getRefundByOrderId(email, 1L);

        assertNotNull(response);
        assertEquals(1L, response.refundId());
        assertEquals(1L, response.orderId());
        assertEquals(
                new BigDecimal("100000.00"),
                response.refundAmount()
        );
        assertEquals(RefundStatus.PENDING, response.status());
    }

    // 2. Reject request when user does not exist

    @Test
    void getRefundByOrderIdShouldThrowWhenUserDoesNotExist() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> refundService.getRefundByOrderId(email, 1L)
        );

        verify(orderRepository, never())
                .findByIdAndUserId(anyLong(), anyLong());
    }

    // 3. Reject request when order does not exist or belongs to another user

    @Test
    void getRefundByOrderIdShouldThrowWhenOrderDoesNotBelongToUser() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> refundService.getRefundByOrderId(email, 1L)
        );

        verify(refundRepository, never()).findByOrderId(anyLong());
    }

    // 4. Reject request when refund does not exist

    @Test
    void getRefundByOrderIdShouldThrowWhenRefundDoesNotExist() {

        when(userRepository.findByEmail(email))
                .thenReturn(Optional.of(user));

        when(orderRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(order));

        when(refundRepository.findByOrderId(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> refundService.getRefundByOrderId(email, 1L)
        );
    }

    // 5. Update PENDING refund to PROCESSING

    @Test
    void updateRefundStatusShouldMovePendingToProcessing() {

        when(refundRepository.findById(1L))
                .thenReturn(Optional.of(refund));

        when(refundRepository.save(any(Refund.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = refundService.updateRefundStatus(
                1L,
                RefundStatus.PROCESSING
        );

        assertEquals(RefundStatus.PROCESSING, response.status());
        assertNull(response.completedDate());

        verify(refundRepository).save(refund);
    }

    // 6. Update PENDING refund to FAILED

    @Test
    void updateRefundStatusShouldMovePendingToFailed() {

        when(refundRepository.findById(1L))
                .thenReturn(Optional.of(refund));

        when(refundRepository.save(any(Refund.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = refundService.updateRefundStatus(
                1L,
                RefundStatus.FAILED
        );

        assertEquals(RefundStatus.FAILED, response.status());
        assertNull(response.completedDate());
    }

    // 7. Update PROCESSING refund to COMPLETED

    @Test
    void updateRefundStatusShouldMoveProcessingToCompleted() {

        refund.setStatus(RefundStatus.PROCESSING);

        when(refundRepository.findById(1L))
                .thenReturn(Optional.of(refund));

        when(refundRepository.save(any(Refund.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = refundService.updateRefundStatus(
                1L,
                RefundStatus.COMPLETED
        );

        assertEquals(RefundStatus.COMPLETED, response.status());
        assertNotNull(response.completedDate());
    }

    // 8. Update PROCESSING refund to FAILED

    @Test
    void updateRefundStatusShouldMoveProcessingToFailed() {

        refund.setStatus(RefundStatus.PROCESSING);

        when(refundRepository.findById(1L))
                .thenReturn(Optional.of(refund));

        when(refundRepository.save(any(Refund.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = refundService.updateRefundStatus(
                1L,
                RefundStatus.FAILED
        );

        assertEquals(RefundStatus.FAILED, response.status());
        assertNull(response.completedDate());
    }

    // 9. Reject invalid transition from PENDING to COMPLETED

    @Test
    void updateRefundStatusShouldRejectPendingToCompleted() {

        when(refundRepository.findById(1L))
                .thenReturn(Optional.of(refund));

        assertThrows(
                IllegalArgumentException.class,
                () -> refundService.updateRefundStatus(
                        1L,
                        RefundStatus.COMPLETED
                )
        );

        verify(refundRepository, never()).save(any(Refund.class));
    }

    // 10. Reject update of completed refund

    @Test
    void updateRefundStatusShouldRejectUpdateOfCompletedRefund() {

        refund.setStatus(RefundStatus.COMPLETED);

        when(refundRepository.findById(1L))
                .thenReturn(Optional.of(refund));

        assertThrows(
                IllegalArgumentException.class,
                () -> refundService.updateRefundStatus(
                        1L,
                        RefundStatus.PROCESSING
                )
        );

        verify(refundRepository, never()).save(any(Refund.class));
    }

    // 11. Reject update of failed refund

    @Test
    void updateRefundStatusShouldRejectUpdateOfFailedRefund() {

        refund.setStatus(RefundStatus.FAILED);

        when(refundRepository.findById(1L))
                .thenReturn(Optional.of(refund));

        assertThrows(
                IllegalArgumentException.class,
                () -> refundService.updateRefundStatus(
                        1L,
                        RefundStatus.PROCESSING
                )
        );

        verify(refundRepository, never()).save(any(Refund.class));
    }

    // 12. Reject update when refund does not exist

    @Test
    void updateRefundStatusShouldThrowWhenRefundDoesNotExist() {

        when(refundRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> refundService.updateRefundStatus(
                        1L,
                        RefundStatus.PROCESSING
                )
        );

        verify(refundRepository, never()).save(any(Refund.class));
    }
}
