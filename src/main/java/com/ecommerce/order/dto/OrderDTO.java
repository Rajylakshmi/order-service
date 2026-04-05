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

    public OrderDTO(Long id, String orderNumber, String userId, List<OrderItemDTO> items, BigDecimal subtotal,
   BigDecimal tax, BigDecimal shippingCost, BigDecimal discountAmount, BigDecimal totalAmount,
   OrderStatus status, PaymentStatus paymentStatus, String shippingAddress, String billingAddress,
   LocalDateTime createdAt, LocalDateTime updatedAt, LocalDateTime paidAt, LocalDateTime shippedAt,
   LocalDateTime deliveredAt, LocalDateTime cancelledAt, String razorpayOrderId, String paymentLink) {
  this.id = id;
  this.orderNumber = orderNumber;
  this.userId = userId;
  this.items = items;
  this.subtotal = subtotal;
  this.tax = tax;
  this.shippingCost = shippingCost;
  this.discountAmount = discountAmount;
  this.totalAmount = totalAmount;
  this.status = status;
  this.paymentStatus = paymentStatus;
  this.shippingAddress = shippingAddress;
  this.createdAt = createdAt;
  this.updatedAt = updatedAt;
  this.paidAt = paidAt;
  this.shippedAt = shippedAt;
  this.deliveredAt = deliveredAt;
  this.cancelledAt = cancelledAt;
  this.razorpayOrderId = razorpayOrderId;
  this.paymentLink = paymentLink;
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

    @Schema(description = "Razorpay Order ID", example = "order_SZp5InKQs73jxg")
    private String razorpayOrderId;

    @Schema(description = "Payment link for completing payment")
    private String paymentLink;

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

