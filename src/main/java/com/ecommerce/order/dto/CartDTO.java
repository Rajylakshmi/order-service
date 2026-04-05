package com.ecommerce.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Cart DTO for Cart Service integration
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartDTO {
    private String id;  // Changed from Long to String to match Cart Service
    private String userId;
    private List<CartItemDTO> items = new ArrayList<>();
    private BigDecimal totalAmount;
    private Integer totalItems;
    private String couponCode;
    private BigDecimal discountAmount;
    private Boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}


