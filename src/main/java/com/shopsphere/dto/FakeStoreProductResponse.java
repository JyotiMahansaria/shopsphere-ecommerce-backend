
package com.shopsphere.dto;

public record FakeStoreProductResponse(
        Long id,
        String title,
        Double price,
        String description,
        String category,
        String image) {
}
