
package com.shopsphere.service;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.shopsphere.dto.FakeStoreProductResponse;

@Service
public class FakeStoreProductService {

    private static final String FAKE_STORE_API_URL =
            "https://fakestoreapi.com/products/";

    private final RestTemplate restTemplate;

    public FakeStoreProductService(RestTemplateBuilder restTemplateBuilder) {
        this.restTemplate = restTemplateBuilder.build();
    }

    public FakeStoreProductResponse getProductById(Long productId) {

        String url = FAKE_STORE_API_URL + productId;

        return restTemplate.getForObject(
                url,
                FakeStoreProductResponse.class);
    }
}
