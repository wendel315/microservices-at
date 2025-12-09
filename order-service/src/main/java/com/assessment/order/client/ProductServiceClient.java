package com.assessment.order.client;

import com.assessment.order.dto.ProductResponse;
import com.assessment.order.exception.ProductServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProductServiceClient {

    private final WebClient productServiceWebClient;
    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    public ProductResponse getProduct(Long productId) {
        try {
            return productServiceWebClient.get()
                    .uri("/api/products/{id}", productId)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, response ->
                            Mono.error(new ProductServiceException("Product not found: " + productId)))
                    .onStatus(HttpStatusCode::is5xxServerError, response ->
                            Mono.error(new ProductServiceException("Product service error")))
                    .bodyToMono(ProductResponse.class)
                    .timeout(TIMEOUT)
                    .block();
        } catch (ProductServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error calling product service for product {}: {}", productId, e.getMessage());
            throw new ProductServiceException("Failed to communicate with product service", e);
        }
    }

    public boolean checkStock(Long productId, Integer quantity) {
        try {
            Map<String, Boolean> response = productServiceWebClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/products/{id}/stock/check")
                            .queryParam("quantity", quantity)
                            .build(productId))
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, r ->
                            Mono.error(new ProductServiceException("Error checking stock")))
                    .bodyToMono(Map.class)
                    .timeout(TIMEOUT)
                    .block();
            return response != null && Boolean.TRUE.equals(response.get("available"));
        } catch (ProductServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error checking stock for product {}: {}", productId, e.getMessage());
            throw new ProductServiceException("Failed to check stock", e);
        }
    }

    public void decreaseStock(Long productId, Integer quantity) {
        try {
            productServiceWebClient.put()
                    .uri("/api/products/{id}/stock/decrease", productId)
                    .bodyValue(Map.of("quantity", quantity))
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, response ->
                            Mono.error(new ProductServiceException("Error decreasing stock")))
                    .bodyToMono(Void.class)
                    .timeout(TIMEOUT)
                    .block();
        } catch (ProductServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error decreasing stock for product {}: {}", productId, e.getMessage());
            throw new ProductServiceException("Failed to decrease stock", e);
        }
    }

    public void increaseStock(Long productId, Integer quantity) {
        try {
            productServiceWebClient.put()
                    .uri("/api/products/{id}/stock/increase", productId)
                    .bodyValue(Map.of("quantity", quantity))
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, response ->
                            Mono.error(new ProductServiceException("Error increasing stock")))
                    .bodyToMono(Void.class)
                    .timeout(TIMEOUT)
                    .block();
        } catch (ProductServiceException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error increasing stock for product {}: {}", productId, e.getMessage());
            throw new ProductServiceException("Failed to increase stock", e);
        }
    }
}
