package com.ecommapp.orderservice.Config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    @Primary
    public RestClient.Builder restClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    @LoadBalanced
    public RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder();
    }

    @Bean
    public RestClient productRestClient(@LoadBalanced RestClient.Builder restClientBuilder) {
        return restClientBuilder.clone()
                .baseUrl("http://productService").build();
    }

    @Bean
    public RestClient inventoryRestClient(@LoadBalanced RestClient.Builder restClientBuilder) {
        return restClientBuilder.clone()
                .baseUrl("http://inventoryService").build();
    }
}