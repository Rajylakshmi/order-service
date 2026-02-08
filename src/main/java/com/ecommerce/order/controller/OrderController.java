package com.ecommerce.order.controller;

import com.ecommerce.order.dto.CreateOrderRequest;
import com.ecommerce.order.dto.OrderDTO;
import com.ecommerce.order.dto.OrderTrackingDTO;
import com.ecommerce.order.enums.OrderStatus;
import com.ecommerce.order.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for order operations
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Order Management", description = "APIs for managing orders")
public class OrderController {

    private final OrderService orderService;

    /**
     * Create a new order from user's cart
     */
    @PostMapping
    @Operation(summary = "Create order", description = "Create a new order from user's cart")
    public ResponseEntity<OrderDTO> createOrder(
            @Parameter(description = "User ID", required = true)
            @RequestHeader("X-User-Id") String userId,
            @Valid @RequestBody CreateOrderRequest request) {
        log.info("Creating order for user: {}", userId);
        OrderDTO order = orderService.createOrder(userId, request);
        return new ResponseEntity<>(order, HttpStatus.CREATED);
    }

    /**
     * Get order by ID
     */
    @GetMapping("/{orderId}")
    @Operation(summary = "Get order by ID", description = "Retrieve order details by order ID")
    public ResponseEntity<OrderDTO> getOrder(
            @Parameter(description = "Order ID", required = true)
            @PathVariable Long orderId) {
        log.info("Fetching order: {}", orderId);
        OrderDTO order = orderService.getOrder(orderId);
        return ResponseEntity.ok(order);
    }

    /**
     * Get order by order number
     */
    @GetMapping("/number/{orderNumber}")
    @Operation(summary = "Get order by order number", description = "Retrieve order details by order number")
    public ResponseEntity<OrderDTO> getOrderByOrderNumber(
            @Parameter(description = "Order number", required = true)
            @PathVariable String orderNumber) {
        log.info("Fetching order by order number: {}", orderNumber);
        OrderDTO order = orderService.getOrderByOrderNumber(orderNumber);
        return ResponseEntity.ok(order);
    }

    /**
     * Get all orders for a user
     */
    @GetMapping("/user/{userId}")
    @Operation(summary = "Get user orders", description = "Retrieve all orders for a specific user")
    public ResponseEntity<Page<OrderDTO>> getUserOrders(
            @Parameter(description = "User ID", required = true)
            @PathVariable String userId,
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort by field")
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction (asc/desc)")
            @RequestParam(defaultValue = "desc") String sortDir) {
        log.info("Fetching orders for user: {}", userId);
        
        Sort sort = sortDir.equalsIgnoreCase("asc") ? 
            Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<OrderDTO> orders = orderService.getUserOrders(userId, pageable);
        return ResponseEntity.ok(orders);
    }

    /**
     * Get orders by user and status
     */
    @GetMapping("/user/{userId}/status/{status}")
    @Operation(summary = "Get user orders by status", description = "Retrieve orders for a user filtered by status")
    public ResponseEntity<Page<OrderDTO>> getUserOrdersByStatus(
            @Parameter(description = "User ID", required = true)
            @PathVariable String userId,
            @Parameter(description = "Order status", required = true)
            @PathVariable OrderStatus status,
            @Parameter(description = "Page number (0-based)")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size")
            @RequestParam(defaultValue = "10") int size) {
        log.info("Fetching orders for user: {} with status: {}", userId, status);
        
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<OrderDTO> orders = orderService.getUserOrdersByStatus(userId, status, pageable);
        return ResponseEntity.ok(orders);
    }

    /**
     * Update order status
     */
    @PutMapping("/{orderId}/status")
    @Operation(summary = "Update order status", description = "Update the status of an order")
    public ResponseEntity<OrderDTO> updateOrderStatus(
            @Parameter(description = "Order ID", required = true)
            @PathVariable Long orderId,
            @Parameter(description = "New order status", required = true)
            @RequestParam OrderStatus status) {
        log.info("Updating order {} status to: {}", orderId, status);
        OrderDTO order = orderService.updateOrderStatus(orderId, status);
        return ResponseEntity.ok(order);
    }

    /**
     * Cancel order
     */
    @PostMapping("/{orderId}/cancel")
    @Operation(summary = "Cancel order", description = "Cancel an order and process refund if applicable")
    public ResponseEntity<OrderDTO> cancelOrder(
            @Parameter(description = "Order ID", required = true)
            @PathVariable Long orderId,
            @Parameter(description = "Cancellation reason")
            @RequestParam(required = false) String reason) {
        log.info("Cancelling order: {}", orderId);
        OrderDTO order = orderService.cancelOrder(orderId, reason);
        return ResponseEntity.ok(order);
    }

    /**
     * Track order
     */
    @GetMapping("/track/{orderNumber}")
    @Operation(summary = "Track order", description = "Get order tracking information by order number")
    public ResponseEntity<OrderTrackingDTO> trackOrder(
            @Parameter(description = "Order number", required = true)
            @PathVariable String orderNumber) {
        log.info("Tracking order: {}", orderNumber);
        OrderTrackingDTO tracking = orderService.trackOrder(orderNumber);
        return ResponseEntity.ok(tracking);
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Check if the order service is running")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Order Service is running");
    }
}

