
package com.shopsphere.service;

import com.shopsphere.dto.FakeStoreProductResponse;
import com.shopsphere.entity.*;
import com.shopsphere.exception.ResourceNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeliveryEstimateServiceTest {

    @Mock
    private FakeStoreProductService fakeStoreProductService;

    @InjectMocks
    private DeliveryEstimateService deliveryEstimateService;

    private FakeStoreProductResponse product;

    @BeforeEach
    void setUp() {

        product = new FakeStoreProductResponse(
                1L,
                "Test Product",
                99.99,
                "Test product description",
                "electronics",
                "https://example.com/product.jpg"
        );
    }

    // 1. Successful delivery estimate

    @Test
    void estimateDeliveryShouldReturnDeliveryDetails() {

        when(fakeStoreProductService.getProductById(1L))
                .thenReturn(product);

        var response = deliveryEstimateService.estimateDelivery(
                1L,
                "110001"
        );

        assertNotNull(response);
        assertEquals(1L, response.productId());
        assertEquals("Test Product", response.productName());
        assertEquals(99.99, response.productPrice());
        assertEquals("110001", response.deliveryPincode());
        assertEquals(4, response.estimatedDeliveryDays());
        assertEquals(
                LocalDate.now().plusDays(4),
                response.estimatedDeliveryDate()
        );
        assertEquals(
                "Delivery estimate calculated successfully",
                response.message()
        );

        verify(fakeStoreProductService).getProductById(1L);
    }

    // 2. Reject null product ID

    @Test
    void estimateDeliveryShouldRejectNullProductId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> deliveryEstimateService.estimateDelivery(
                        null,
                        "110001"
                )
        );

        verifyNoInteractions(fakeStoreProductService);
    }

    // 3. Reject zero product ID

    @Test
    void estimateDeliveryShouldRejectZeroProductId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> deliveryEstimateService.estimateDelivery(
                        0L,
                        "110001"
                )
        );

        verifyNoInteractions(fakeStoreProductService);
    }

    // 4. Reject negative product ID

    @Test
    void estimateDeliveryShouldRejectNegativeProductId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> deliveryEstimateService.estimateDelivery(
                        -1L,
                        "110001"
                )
        );

        verifyNoInteractions(fakeStoreProductService);
    }

    // 5. Reject null pincode

    @Test
    void estimateDeliveryShouldRejectNullPincode() {

        assertThrows(
                IllegalArgumentException.class,
                () -> deliveryEstimateService.estimateDelivery(
                        1L,
                        null
                )
        );

        verifyNoInteractions(fakeStoreProductService);
    }

    // 6. Reject pincode with fewer than six digits

    @Test
    void estimateDeliveryShouldRejectShortPincode() {

        assertThrows(
                IllegalArgumentException.class,
                () -> deliveryEstimateService.estimateDelivery(
                        1L,
                        "11001"
                )
        );

        verifyNoInteractions(fakeStoreProductService);
    }

    // 7. Reject pincode with more than six digits

    @Test
    void estimateDeliveryShouldRejectLongPincode() {

        assertThrows(
                IllegalArgumentException.class,
                () -> deliveryEstimateService.estimateDelivery(
                        1L,
                        "1100011"
                )
        );

        verifyNoInteractions(fakeStoreProductService);
    }

    // 8. Reject pincode containing alphabets

    @Test
    void estimateDeliveryShouldRejectAlphabeticPincode() {

        assertThrows(
                IllegalArgumentException.class,
                () -> deliveryEstimateService.estimateDelivery(
                        1L,
                        "11AB01"
                )
        );

        verifyNoInteractions(fakeStoreProductService);
    }

    // 9. Reject pincode containing special characters

    @Test
    void estimateDeliveryShouldRejectPincodeWithSpecialCharacters() {

        assertThrows(
                IllegalArgumentException.class,
                () -> deliveryEstimateService.estimateDelivery(
                        1L,
                        "110-01"
                )
        );

        verifyNoInteractions(fakeStoreProductService);
    }

    // 10. Handle product details retrieval failure

    @Test
    void estimateDeliveryShouldThrowWhenProductDetailsAreNull() {

        when(fakeStoreProductService.getProductById(1L))
                .thenReturn(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> deliveryEstimateService.estimateDelivery(
                        1L,
                        "110001"
                )
        );

        assertEquals(
                "Product details could not be retrieved",
                exception.getMessage()
        );
    }
}
