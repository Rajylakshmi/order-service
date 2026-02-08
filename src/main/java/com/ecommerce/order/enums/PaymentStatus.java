package com.ecommerce.order.enums;

/**
 * Payment Status Enum
 */
public enum PaymentStatus {
    PENDING,      // Payment not yet initiated
    PROCESSING,   // Payment being processed
    COMPLETED,    // Payment successful
    FAILED,       // Payment failed
    REFUNDED,     // Payment refunded
    CANCELLED     // Payment cancelled
}

