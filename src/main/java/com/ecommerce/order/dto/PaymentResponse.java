package com.ecommerce.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Payment Response DTO from Payment Service
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponse {
    private String paymentId;
    private String orderId;
    private String status;
    private String paymentMethod;
    private String transactionId;
    private String message;
    private String razorpayOrderId;
    private String razorpayPaymentId;
}

