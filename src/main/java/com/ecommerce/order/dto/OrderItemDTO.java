package com.ecommerce.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Order Item Data Transfer Object
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Order item information")
public class OrderItemDTO {

    public OrderItemDTO(Long id, String productId, String productName, Integer quantity, BigDecimal price,
   BigDecimal subtotal) {
  this.id = id;
  this.productId = productId;
  this.productName = productName;
  this.quantity = quantity;
  this.price = price;
  this.subtotal = subtotal;
 }

	@Schema(description = "Order item ID", example = "1")
    private Long id;

    @Schema(description = "Product ID", example = "507f1f77bcf86cd799439011")
    private String productId;

    @Schema(description = "Product name", example = "Wireless Mouse")
    private String productName;

    @Schema(description = "Product price", example = "29.99")
    private BigDecimal price;

    @Schema(description = "Quantity", example = "2")
    private Integer quantity;

    @Schema(description = "Subtotal", example = "59.98")
    private BigDecimal subtotal;

    @Schema(description = "Product image URL")
    private String imageUrl;

    @Schema(description = "Category name", example = "Electronics")
    private String categoryName;

    @Schema(description = "SKU", example = "WM-001")
    private String sku;

    @Schema(description = "Creation timestamp")
    private LocalDateTime createdAt;

    @Schema(description = "Last update timestamp")
    private LocalDateTime updatedAt;
}

