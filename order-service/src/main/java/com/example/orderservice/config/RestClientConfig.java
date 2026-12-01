package com.example.orderservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;

/**
 * Builds the RestClient used to call product-service.
 * httpx analogy: {@code httpx.Client(base_url=..., timeout=httpx.Timeout(5, connect=2))},
 * created once and shared.
 *
 * <p>Timeouts matter: without them, a hung product-service would hang every order request too.
 */
@Configuration
public class RestClientConfig {

    @Bean
    RestClient productServiceRestClient(RestClient.Builder builder, ProductServiceProperties properties) {
        HttpClient httpClient = HttpClient.newBuilder()
                .connectTimeout(properties.connectTimeout())
                .build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(properties.readTimeout());

        // The injected Builder is pre-configured by Spring Boot (same JSON mapper as the rest of the app).
        return builder
                .baseUrl(properties.baseUrl())
                .requestFactory(requestFactory)
                .build();
    }
}
