
package com.shopsphere.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import com.shopsphere.dto.CategoryRequest;
import com.shopsphere.dto.CategoryResponse;
import com.shopsphere.entity.Category;
import com.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.repository.CategoryRepository;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryService categoryService;

    private Category category;

    @BeforeEach
    void setUp() {
        category = new Category("Electronics", "Electronic products");
        ReflectionTestUtils.setField(category, "id", 1L);
    }

    @Test
    void createCategoryShouldSaveCategorySuccessfully() {

        CategoryRequest request = new CategoryRequest(
                "Electronics",
                "Electronic products"
        );

        when(categoryRepository.existsByNameIgnoreCase("Electronics"))
                .thenReturn(false);

        when(categoryRepository.save(any(Category.class)))
                .thenAnswer(invocation -> {
                    Category saved = invocation.getArgument(0);
                    ReflectionTestUtils.setField(saved, "id", 1L);
                    return saved;
                });

        CategoryResponse response = categoryService.createCategory(request);

        assertEquals(1L, response.id());
        assertEquals("Electronics", response.name());
        assertEquals("Electronic products", response.description());

        verify(categoryRepository).save(any(Category.class));
    }

    @Test
    void createCategoryShouldThrowExceptionForDuplicateName() {

        CategoryRequest request = new CategoryRequest(
                "Electronics",
                "Electronic products"
        );

        when(categoryRepository.existsByNameIgnoreCase("Electronics"))
                .thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> categoryService.createCategory(request)
        );

        assertEquals("Category name already exists", exception.getMessage());

        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    void getAllCategoriesShouldReturnAllCategories() {

        Category secondCategory = new Category(
                "Books",
                "Books and study materials"
        );

        ReflectionTestUtils.setField(secondCategory, "id", 2L);

        when(categoryRepository.findAll())
                .thenReturn(List.of(category, secondCategory));

        List<CategoryResponse> responses = categoryService.getAllCategories();

        assertEquals(2, responses.size());
        assertEquals("Electronics", responses.get(0).name());
        assertEquals("Books", responses.get(1).name());
    }

    @Test
    void getCategoryByIdShouldReturnCategory() {

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        CategoryResponse response = categoryService.getCategoryById(1L);

        assertEquals(1L, response.id());
        assertEquals("Electronics", response.name());
        assertEquals("Electronic products", response.description());
    }

    @Test
    void getCategoryByIdShouldThrowExceptionWhenNotFound() {

        when(categoryRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> categoryService.getCategoryById(99L)
        );
    }

    @Test
    void updateCategoryShouldUpdateExistingCategory() {

        CategoryRequest request = new CategoryRequest(
                "Electronics and Gadgets",
                "Updated description"
        );

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        when(categoryRepository.existsByNameIgnoreCase(
                "Electronics and Gadgets"))
                .thenReturn(false);

        when(categoryRepository.save(any(Category.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CategoryResponse response = categoryService.updateCategory(1L, request);

        assertEquals("Electronics and Gadgets", response.name());
        assertEquals("Updated description", response.description());

        verify(categoryRepository).save(category);
    }

    @Test
    void deleteCategoryShouldDeleteExistingCategory() {

        when(categoryRepository.findById(1L))
                .thenReturn(Optional.of(category));

        categoryService.deleteCategory(1L);

        verify(categoryRepository).delete(category);
    }
}
