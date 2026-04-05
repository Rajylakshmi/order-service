package com.ecommerce.order.client;

import com.ecommerce.order.dto.PaymentResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Client for Payment Service communication
 */
@Service
@Slf4j
public class PaymentServiceClient {

    private final WebClient webClient;

    public PaymentServiceClient(WebClient.Builder webClientBuilder) {
        this.webClient = webClientBuilder
                .baseUrl("http://payment-service")
                .build();
    }

    /**
     * Initiate payment
     */
    @CircuitBreaker(name = "paymentService", fallbackMethod = "initiatePaymentFallback")
    @Retry(name = "paymentService")
    public PaymentResponse initiatePayment(String userId, String orderId, BigDecimal amount, String paymentMethod) {
        log.info("Initiating payment for order: {}, amount: {}", orderId, amount);
        
        Map<String, Object> paymentRequest = Map.of(
                "orderId", orderId,
                "amount", amount,
                "paymentMethod", paymentMethod
        );
        
        return webClient.post()
                .uri("/api/payments/initiate")
                .header("X-User-Id", userId)
                .bodyValue(paymentRequest)
                .retrieve()
                .bodyToMono(PaymentResponse.class)
                .block();
    }

    /**
     * Verify payment
     */
    @CircuitBreaker(name = "paymentService", fallbackMethod = "verifyPaymentFallback")
    @Retry(name = "paymentService")
    public PaymentResponse verifyPayment(String paymentId) {
        log.info("Verifying payment: {}", paymentId);
        
        return webClient.get()
                .uri("/api/payments/{paymentId}", paymentId)
                .retrieve()
                .bodyToMono(PaymentResponse.class)
                .block();
    }

    /**
     * Process refund
     */
    @CircuitBreaker(name = "paymentService", fallbackMethod = "refundPaymentFallback")
    @Retry(name = "paymentService")
    public PaymentResponse refundPayment(String paymentId, BigDecimal amount) {
        log.info("Processing refund for payment: {}, amount: {}", paymentId, amount);
        
        Map<String, Object> refundRequest = Map.of(
                "paymentId", paymentId,
                "amount", amount
        );
        
        return webClient.post()
                .uri("/api/payments/refund")
                .bodyValue(refundRequest)
                .retrieve()
                .bodyToMono(PaymentResponse.class)
                .block();
    }

    /**
     * Fallback for initiate payment
     */
    private PaymentResponse initiatePaymentFallback(String userId, String orderId, BigDecimal amount, String paymentMethod, Exception ex) {
        log.error("Payment Service unavailable. Cannot initiate payment for order: {}", orderId, ex);
        PaymentResponse response = new PaymentResponse();
        response.setStatus("FAILED");
        response.setMessage("Payment service temporarily unavailable");
        return response;
    }

    /**
     * Fallback for verify payment
     */
    private PaymentResponse verifyPaymentFallback(String paymentId, Exception ex) {
        log.error("Payment Service unavailable. Cannot verify payment: {}", paymentId, ex);
        PaymentResponse response = new PaymentResponse();
        response.setStatus("UNKNOWN");
        response.setMessage("Payment verification service temporarily unavailable");
        return response;
    }

    /**
     * Fallback for refund payment
     */
    private PaymentResponse refundPaymentFallback(String paymentId, BigDecimal amount, Exception ex) {
        log.error("Payment Service unavailable. Cannot process refund for payment: {}", paymentId, ex);
        PaymentResponse response = new PaymentResponse();
        response.setStatus("FAILED");
        response.setMessage("Refund service temporarily unavailable");
        return response;
    }
}

