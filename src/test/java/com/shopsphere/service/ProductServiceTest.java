
package com.shopsphere.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.mockito.ArgumentMatchers.eq;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import com.shopsphere.dto.ProductRequest;
import com.shopsphere.dto.ProductResponse;
import com.shopsphere.entity.Category;
import com.shopsphere.entity.Product;
import com.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.repository.CategoryRepository;
import com.shopsphere.repository.ProductRepository;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository products;

    @Mock
    private CategoryRepository categories;

    @InjectMocks
    private ProductService productService;

    private Category category;
    private Product product;

    @BeforeEach
    void setUp() {

        category = new Category("Electronics", "Electronic products");
        ReflectionTestUtils.setField(category, "id", 1L);

        product = new Product(
                "Laptop",
                "HP Laptop",
                new BigDecimal("45000.00"),
                10,
                category
        );

        ReflectionTestUtils.setField(product, "id", 1L);
    }

    @Test
    void createProductShouldSaveProductSuccessfully() {

        ProductRequest request = new ProductRequest(
                "Laptop",
                "HP Laptop",
                new BigDecimal("45000.00"),
                10,
                1L
        );

        when(categories.findById(1L)).thenReturn(Optional.of(category));

        when(products.save(any(Product.class)))
                .thenAnswer(invocation -> {
                    Product saved = invocation.getArgument(0);
                    ReflectionTestUtils.setField(saved, "id", 1L);
                    return saved;
                });

        ProductResponse response = productService.create(request);

        assertEquals(1L, response.id());
        assertEquals("Laptop", response.name());
        assertEquals("HP Laptop", response.description());
        assertEquals(new BigDecimal("45000.00"), response.price());
        assertEquals(10, response.stock());
        assertEquals(1L, response.categoryId());
        assertEquals("Electronics", response.categoryName());

        verify(products).save(any(Product.class));
    }

    @Test
    void createProductShouldThrowExceptionForInvalidCategory() {

        ProductRequest request = new ProductRequest(
                "Laptop",
                "HP Laptop",
                new BigDecimal("45000.00"),
                10,
                99L
        );

        when(categories.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.create(request)
        );

        verify(products, never()).save(any(Product.class));
    }

    @Test
    void getProductShouldReturnProductDetails() {

        when(products.findById(1L)).thenReturn(Optional.of(product));

        ProductResponse response = productService.get(1L);

        assertEquals(1L, response.id());
        assertEquals("Laptop", response.name());
        assertEquals(new BigDecimal("45000.00"), response.price());
        assertEquals("Electronics", response.categoryName());
    }

    @Test
    void getProductShouldThrowExceptionWhenProductNotFound() {

        when(products.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> productService.get(99L)
        );
    }

    @Test
    void searchProductsShouldReturnPaginatedResults() {

        Pageable pageable = PageRequest.of(0, 10);

        Page<Product> productPage = new PageImpl<>(
                List.of(product),
                pageable,
                1
        );

        when(products.search(
                eq("Laptop"),
                eq(1L),
                eq(new BigDecimal("40000")),
                eq(new BigDecimal("50000")),
                any(Pageable.class)
        )).thenReturn(productPage);

        Page<ProductResponse> response = productService.search(
                "Laptop",
                1L,
                new BigDecimal("40000"),
                new BigDecimal("50000"),
                0,
                10,
                "price",
                "ASC"
        );

        assertEquals(1, response.getTotalElements());
        assertEquals("Laptop", response.getContent().get(0).name());
        assertEquals(0, response.getNumber());
        assertEquals(10, response.getSize());
    }

    @Test
    void searchProductsShouldThrowExceptionForInvalidPageOrSize() {

        assertThrows(
                IllegalArgumentException.class,
                () -> productService.search(
                        null, null, null, null,
                        -1, 10, "price", "ASC"
                )
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> productService.search(
                        null, null, null, null,
                        0, 101, "price", "ASC"
                )
        );
    }

    @Test
    void searchProductsShouldThrowExceptionWhenMinimumPriceExceedsMaximum() {

        assertThrows(
                IllegalArgumentException.class,
                () -> productService.search(
                        null,
                        null,
                        new BigDecimal("60000"),
                        new BigDecimal("40000"),
                        0,
                        10,
                        "price",
                        "ASC"
                )
        );
    }

    @Test
    void searchProductsShouldThrowExceptionForInvalidSortField() {

        assertThrows(
                IllegalArgumentException.class,
                () -> productService.search(
                        null, null, null, null,
                        0, 10, "stock", "ASC"
                )
        );
    }

    @Test
    void updateProductShouldUpdateExistingProduct() {

        ProductRequest request = new ProductRequest(
                "Updated Laptop",
                "Updated description",
                new BigDecimal("55000.00"),
                20,
                1L
        );

        when(products.findById(1L)).thenReturn(Optional.of(product));
        when(categories.findById(1L)).thenReturn(Optional.of(category));
        when(products.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponse response = productService.update(1L, request);

        assertEquals("Updated Laptop", response.name());
        assertEquals("Updated description", response.description());
        assertEquals(new BigDecimal("55000.00"), response.price());
        assertEquals(20, response.stock());

        verify(products).save(product);
    }

    @Test
    void deleteProductShouldDeleteExistingProduct() {

        when(products.findById(1L)).thenReturn(Optional.of(product));

        productService.delete(1L);

        verify(products).delete(product);
    }
}
