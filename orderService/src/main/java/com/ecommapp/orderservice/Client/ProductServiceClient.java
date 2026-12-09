package com.ecommapp.orderservice.Client;

import com.ecommapp.orderservice.Dto.ApiResponse;
import com.ecommapp.orderservice.Dto.product.ProductResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class ProductServiceClient {

    private final RestClient productRestClient;

    public ProductServiceClient(@Qualifier("productRestClient") RestClient productRestClient){
        this.productRestClient = productRestClient;
    }

    public ProductResponse getProductById(String productId){
        ApiResponse<ProductResponse> response = productRestClient
                .get()
                .uri("/api/products/{id}", productId)
                .retrieve()
                .body(new ParameterizedTypeReference<ApiResponse<ProductResponse>>() {});

        if (response == null || response.data() == null)
            throw new IllegalStateException("Empty response for product : " + productId);

        return response.data();
    }
}
