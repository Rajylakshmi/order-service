package com.ecommerce.order.enums;

/**
 * Order Status Enum
 * Represents the lifecycle of an order
 */
public enum OrderStatus {
    PENDING,           // Order created, awaiting payment
    PAYMENT_PENDING,   // Payment initiated
    PAYMENT_FAILED,    // Payment failed
    CONFIRMED,         // Payment successful, order confirmed
    PROCESSING,        // Order being prepared
    SHIPPED,           // Order shipped
    DELIVERED,         // Order delivered
    CANCELLED,         // Order cancelled
    REFUNDED,
    OUT_FOR_DELIVERY,
    FAILED,
    RETURNED
    // Order refunded
}

