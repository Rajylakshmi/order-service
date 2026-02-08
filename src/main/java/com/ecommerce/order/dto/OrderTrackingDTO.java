package com.ecommerce.order.dto;

import com.ecommerce.order.enums.OrderStatus;
import com.ecommerce.order.enums.PaymentStatus;

import java.time.LocalDateTime;

/**
 * DTO for order tracking information
 */
public record OrderTrackingDTO(
        String orderNumber,
        OrderStatus status,
        PaymentStatus paymentStatus,
        LocalDateTime orderedAt,
        LocalDateTime paidAt,
        LocalDateTime shippedAt,
        LocalDateTime deliveredAt,
        LocalDateTime cancelledAt,
        String shippingAddress
) {
}

