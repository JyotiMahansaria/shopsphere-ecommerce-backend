package com.shopsphere.service;

import com.shopsphere.dto.*;
import com.shopsphere.entity.*;
import com.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.repository.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.Set;

@Service
@Transactional
public class ProductService {

    private final ProductRepository products;
    private final CategoryRepository categories;

    public ProductService(ProductRepository products, CategoryRepository categories) {
        this.products = products;
        this.categories = categories;
    }

    public ProductResponse create(ProductRequest r) {
        Product p = new Product(r.name(), r.description(), r.price(), r.stock(), category(r.categoryId()));
        return response(products.save(p));
    }

    @Transactional(readOnly = true)
    public ProductResponse get(Long id) {
        return products.findById(id).map(this::response)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> search(String keyword, Long categoryId, BigDecimal min, BigDecimal max, int page,
            int size, String sortBy, String direction) {
        if (page < 0 || size < 1 || size > 100)
            throw new IllegalArgumentException("page must be >= 0 and size must be between 1 and 100");
        if (min != null && max != null && min.compareTo(max) > 0)
            throw new IllegalArgumentException("minPrice cannot exceed maxPrice");
        if (!Set.of("name", "price", "id").contains(sortBy))
            throw new IllegalArgumentException("sortBy must be name, price, or id");
        Sort sort = "DESC".equalsIgnoreCase(direction) ? Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        return products.search(keyword, categoryId, min, max, PageRequest.of(page, size, sort)).map(this::response);
    }

    public ProductResponse update(Long id, ProductRequest r) {
        Product p = products.findById(id).orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
        p.setName(r.name());
        p.setDescription(r.description());
        p.setPrice(r.price());
        p.setStock(r.stock());
        p.setCategory(category(r.categoryId()));
        return response(products.save(p));
    }

    public void delete(Long id) {
        Product p = products.findById(id).orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
        products.delete(p);
    }

    private Category category(Long id) {
        if (id == null)
            return null;
        return categories.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category not found: " + id));
    }

    private ProductResponse response(Product p) {
        Category c = p.getCategory();
        return new ProductResponse(p.getId(), p.getName(), p.getDescription(), p.getPrice(), p.getStock(),
                c == null ? null : c.getId(), c == null ? null : c.getName());
    }
}
