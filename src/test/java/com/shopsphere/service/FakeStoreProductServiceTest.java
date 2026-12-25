
package com.shopsphere.service;

import com.shopsphere.dto.FakeStoreProductResponse;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FakeStoreProductServiceTest {

    @Mock
    private RestTemplateBuilder restTemplateBuilder;

    @Mock
    private RestTemplate restTemplate;

    private FakeStoreProductService fakeStoreProductService;

    private FakeStoreProductResponse product;

    @BeforeEach
    void setUp() {

        when(restTemplateBuilder.build())
                .thenReturn(restTemplate);

        fakeStoreProductService =
                new FakeStoreProductService(restTemplateBuilder);

        product = new FakeStoreProductResponse(
                1L,
                "Test Product",
                99.99,
                "Test product description",
                "electronics",
                "https://example.com/product.jpg"
        );
    }

    // 1. Successfully retrieve product

    @Test
    void getProductByIdShouldReturnProductDetails() {

        when(restTemplate.getForObject(
                "https://fakestoreapi.com/products/1",
                FakeStoreProductResponse.class
        )).thenReturn(product);

        FakeStoreProductResponse response =
                fakeStoreProductService.getProductById(1L);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("Test Product", response.title());
        assertEquals(99.99, response.price());
        assertEquals("electronics", response.category());

        verify(restTemplate).getForObject(
                "https://fakestoreapi.com/products/1",
                FakeStoreProductResponse.class
        );
    }

    // 2. Return null when API returns null

    @Test
    void getProductByIdShouldReturnNullWhenApiReturnsNull() {

        when(restTemplate.getForObject(
                "https://fakestoreapi.com/products/999",
                FakeStoreProductResponse.class
        )).thenReturn(null);

        FakeStoreProductResponse response =
                fakeStoreProductService.getProductById(999L);

        assertNull(response);
    }

    // 3. Verify correct product ID is appended to API URL

    @Test
    void getProductByIdShouldUseCorrectProductIdInUrl() {

        when(restTemplate.getForObject(
                "https://fakestoreapi.com/products/5",
                FakeStoreProductResponse.class
        )).thenReturn(product);

        fakeStoreProductService.getProductById(5L);

        verify(restTemplate).getForObject(
                "https://fakestoreapi.com/products/5",
                FakeStoreProductResponse.class
        );
    }

    // 4. Propagate API-related exception

    @Test
    void getProductByIdShouldPropagateApiException() {

        when(restTemplate.getForObject(
                "https://fakestoreapi.com/products/1",
                FakeStoreProductResponse.class
        )).thenThrow(new RuntimeException("External API unavailable"));

        RuntimeException exception = assertThrows(
                RuntimeException.class,
                () -> fakeStoreProductService.getProductById(1L)
        );

        assertEquals(
                "External API unavailable",
                exception.getMessage()
        );
    }
}
