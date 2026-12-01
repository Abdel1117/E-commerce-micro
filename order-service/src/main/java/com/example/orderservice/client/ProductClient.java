package com.example.orderservice.client;

import com.example.orderservice.exception.ProductServiceUnavailableException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Optional;

/**
 * Synchronous REST calls to product-service. All HTTP details live here, so OrderService
 * only deals with "product found / not found / service down".
 *
 * <p>httpx analogy:
 * <pre>
 *   r = client.get(f"/products/{id}")
 *   if r.status_code == 404: return None
 *   r.raise_for_status()
 *   return Product(**r.json())
 * </pre>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ProductClient {

    /** The bean built in RestClientConfig (base URL + timeouts already set). */
    private final RestClient productServiceRestClient;

    /**
     * @return the product, or empty if product-service answered 404
     * @throws ProductServiceUnavailableException if product-service is down, times out, or fails
     */
    public Optional<ProductResponse> findById(Long productId) {
        try {
            ProductResponse product = productServiceRestClient.get()
                    .uri("/products/{id}", productId)
                    .retrieve() // throws on 4xx/5xx, see the catch blocks
                    .body(ProductResponse.class);
            return Optional.ofNullable(product);
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        } catch (RestClientException e) {
            // Connection refused, timeout (ResourceAccessException), 5xx, unreadable body...
            // From our point of view, product-service is unavailable.
            log.warn("product-service call failed for product {}: {}", productId, e.getMessage());
            throw new ProductServiceUnavailableException(e);
        }
    }
}
