package com.ecommerce.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * Request DTO for creating an order
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Request to create an order")
public class CreateOrderRequest {

    @NotBlank(message = "Shipping address is required")
    @Schema(description = "Shipping address", example = "123 Main St, Apt 4B", required = true)
    private String shippingAddress;

    @NotBlank(message = "Shipping city is required")
    @Schema(description = "Shipping city", example = "Mumbai", required = true)
    private String shippingCity;

    @NotBlank(message = "Shipping state is required")
    @Schema(description = "Shipping state", example = "Maharashtra", required = true)
    private String shippingState;

    @NotBlank(message = "Shipping zip code is required")
    @Schema(description = "Shipping zip code", example = "400001", required = true)
    private String shippingZipCode;

    @NotBlank(message = "Shipping country is required")
    @Schema(description = "Shipping country", example = "India", required = true)
    private String shippingCountry;

    @Schema(description = "Billing address (if different from shipping)")
    private String billingAddress;

    @Schema(description = "Billing city")
    private String billingCity;

    @Schema(description = "Billing state")
    private String billingState;

    @Schema(description = "Billing zip code")
    private String billingZipCode;

    @Schema(description = "Billing country")
    private String billingCountry;

    @NotBlank(message = "Customer email is required")
    @Email(message = "Invalid email format")
    @Schema(description = "Customer email", example = "customer@example.com", required = true)
    private String customerEmail;

    @NotBlank(message = "Customer phone is required")
    @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Invalid phone number format")
    @Schema(description = "Customer phone", example = "+91-9876543210", required = true)
    private String customerPhone;

    @Schema(description = "Order notes")
    private String notes;

    @Schema(description = "Shipping cost", example = "10.00")
    private BigDecimal shippingCost;

    @Schema(description = "Payment method", example = "RAZORPAY")
    private String paymentMethod;
}

