package com.ecommerce.order.client;

import com.ecommerce.order.dto.CartDTO;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

/**
 * Client for Cart Service communication
 */
@Service
@Slf4j
public class CartServiceClient {

    private final WebClient webClient;

    public CartServiceClient(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
                .baseUrl("http://cart-service")
                .build();
    }

    /**
     * Get user's cart
     */
    @CircuitBreaker(name = "cartService", fallbackMethod = "getCartFallback")
    @Retry(name = "cartService")
    public CartDTO getCart(String userId) {
        log.info("Fetching cart for user: {}", userId);
        
        return webClient.get()
                .uri("/cart")
                .header("X-User-Id", userId)
                .retrieve()
                .bodyToMono(CartDTO.class)
                .block();
    }

    /**
     * Clear user's cart
     */
    @CircuitBreaker(name = "cartService", fallbackMethod = "clearCartFallback")
    @Retry(name = "cartService")
    public void clearCart(String userId) {
        log.info("Clearing cart for user: {}", userId);
        
        webClient.delete()
                .uri("/cart")
                .header("X-User-Id", userId)
                .retrieve()
                .bodyToMono(Void.class)
                .block();
    }

    /**
     * Fallback method for getCart
     */
    private CartDTO getCartFallback(String userId, Exception ex) {
        log.error("Cart Service unavailable. Cannot fetch cart for user: {}", userId, ex);
        return null;
    }

    /**
     * Fallback method for clearCart
     */
    private void clearCartFallback(String userId, Exception ex) {
        log.error("Cart Service unavailable. Cannot clear cart for user: {}", userId, ex);
    }
}
