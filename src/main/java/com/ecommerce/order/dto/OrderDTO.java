package com.ecommerce.order.dto;

import com.ecommerce.order.enums.OrderStatus;
import com.ecommerce.order.enums.PaymentStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Order Data Transfer Object
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Order information")
public class OrderDTO {

    public OrderDTO(Long id2, String orderNumber2, String userId2, List<OrderItemDTO> itemDTOs, BigDecimal subtotal2,
			BigDecimal tax2, BigDecimal shippingCost2, BigDecimal discountAmount2, BigDecimal totalAmount2,
			OrderStatus status2, PaymentStatus paymentStatus2, String shippingAddress2, String billingAddress,
			LocalDateTime createdAt2, LocalDateTime updatedAt2, LocalDateTime paidAt2, LocalDateTime shippedAt2,
			LocalDateTime deliveredAt2, LocalDateTime cancelledAt2) {
		// TODO Auto-generated constructor stub
	}

	@Schema(description = "Order ID", example = "1")
    private Long id;

    @Schema(description = "Order number", example = "ORD-2024-001")
    private String orderNumber;

    @Schema(description = "User ID", example = "user123")
    private String userId;

    @Schema(description = "Order items")
    private List<OrderItemDTO> items = new ArrayList<>();

    @Schema(description = "Subtotal amount", example = "299.99")
    private BigDecimal subtotal;

    @Schema(description = "Tax amount", example = "29.99")
    private BigDecimal tax;

    @Schema(description = "Shipping cost", example = "10.00")
    private BigDecimal shippingCost;

    @Schema(description = "Discount amount", example = "30.00")
    private BigDecimal discountAmount;

    @Schema(description = "Total amount", example = "309.98")
    private BigDecimal totalAmount;

    @Schema(description = "Order status", example = "CONFIRMED")
    private OrderStatus status;

    @Schema(description = "Payment status", example = "COMPLETED")
    private PaymentStatus paymentStatus;

    @Schema(description = "Payment ID", example = "pay_123456")
    private String paymentId;

    @Schema(description = "Payment method", example = "RAZORPAY")
    private String paymentMethod;

    @Schema(description = "Shipping address", example = "123 Main St, Apt 4B")
    private String shippingAddress;

    @Schema(description = "Shipping city", example = "Mumbai")
    private String shippingCity;

    @Schema(description = "Shipping state", example = "Maharashtra")
    private String shippingState;

    @Schema(description = "Shipping zip code", example = "400001")
    private String shippingZipCode;

    @Schema(description = "Shipping country", example = "India")
    private String shippingCountry;

    @Schema(description = "Customer email", example = "customer@example.com")
    private String customerEmail;

    @Schema(description = "Customer phone", example = "+91-9876543210")
    private String customerPhone;

    @Schema(description = "Order notes")
    private String notes;

    @Schema(description = "Payment timestamp")
    private LocalDateTime paidAt;

    @Schema(description = "Shipping timestamp")
    private LocalDateTime shippedAt;

    @Schema(description = "Delivery timestamp")
    private LocalDateTime deliveredAt;

    @Schema(description = "Cancellation timestamp")
    private LocalDateTime cancelledAt;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;
}

