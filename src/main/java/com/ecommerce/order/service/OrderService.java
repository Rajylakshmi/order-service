package com.ecommerce.order.service;

import com.ecommerce.order.client.CartServiceClient;
import com.ecommerce.order.client.PaymentServiceClient;
import com.ecommerce.order.dto.*;
import com.ecommerce.order.enums.OrderStatus;
import com.ecommerce.order.enums.PaymentStatus;
import com.ecommerce.order.exception.OrderNotFoundException;
import com.ecommerce.order.exception.OrderProcessingException;
import com.ecommerce.order.model.Order;
import com.ecommerce.order.model.OrderItem;
import com.ecommerce.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for managing orders
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartServiceClient cartServiceClient;
    private final PaymentServiceClient paymentServiceClient;

    /**
     * Create order from user's cart
     */
    @Transactional
    public OrderDTO createOrder(String userId, CreateOrderRequest request) {
        log.info("Creating order for user: {}", userId);

        // Get cart from Cart Service
        CartDTO cart = cartServiceClient.getCart(userId);
        if (cart == null || cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new OrderProcessingException("Cart is empty. Cannot create order.");
        }

        // Create order
        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setUserId(userId);
        
        // Set addresses
        order.setShippingAddress(request.getShippingAddress());
        order.setBillingAddress(request.getBillingAddress() != null ?
            request.getBillingAddress() : request.getShippingAddress());
        
        // Convert cart items to order items
        List<OrderItem> orderItems = cart.getItems().stream()
                .map(cartItem -> {
                    OrderItem orderItem = new OrderItem();
                    orderItem.setProductId(cartItem.getProductId());
                    orderItem.setProductName(cartItem.getProductName());
                    orderItem.setQuantity(cartItem.getQuantity());
                    orderItem.setPrice(cartItem.getPrice());
                    orderItem.setSubtotal(cartItem.getSubtotal());
                    orderItem.setOrder(order);
                    return orderItem;
                })
                .collect(Collectors.toList());
        
        order.setItems(orderItems);
        
        // Set amounts
        order.setSubtotal(cart.getTotalAmount());
        order.setDiscountAmount(cart.getDiscountAmount());
        order.setShippingCost(calculateShippingCost(cart.getTotalAmount()));
        order.setTax(calculateTax(cart.getTotalAmount()));
        
        // Calculate totals
        order.calculateTotals();
        
        // Set initial status
        order.setStatus(OrderStatus.PENDING);
        order.setPaymentStatus(PaymentStatus.PENDING);
        
        // Save order
        Order savedOrder = orderRepository.save(order);
        log.info("Order created with order number: {}", savedOrder.getOrderNumber());

        // Initiate payment
        try {
            PaymentResponse paymentResponse = paymentServiceClient.initiatePayment(
                savedOrder.getId().toString(),
                savedOrder.getTotalAmount(),
                request.getPaymentMethod()
            );
            
            if (paymentResponse != null && "SUCCESS".equals(paymentResponse.getStatus())) {
                savedOrder.setPaymentStatus(PaymentStatus.COMPLETED);
                savedOrder.setPaidAt(LocalDateTime.now());
                savedOrder.updateStatus(OrderStatus.CONFIRMED);
                orderRepository.save(savedOrder);
                
                // Clear cart after successful payment
                cartServiceClient.clearCart(userId);
                log.info("Payment successful and cart cleared for order: {}", savedOrder.getOrderNumber());
            } else {
                savedOrder.setPaymentStatus(PaymentStatus.FAILED);
                orderRepository.save(savedOrder);
                throw new OrderProcessingException("Payment initiation failed");
            }
        } catch (Exception e) {
            log.error("Payment initiation failed for order: {}", savedOrder.getOrderNumber(), e);
            savedOrder.setPaymentStatus(PaymentStatus.FAILED);
            orderRepository.save(savedOrder);
            throw new OrderProcessingException("Payment processing failed: " + e.getMessage());
        }

        return convertToDTO(savedOrder);
    }

    /**
     * Get order by ID
     */
    public OrderDTO getOrder(Long orderId) {
        log.info("Fetching order: {}", orderId);
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));
        return convertToDTO(order);
    }

    /**
     * Get order by order number
     */
    public OrderDTO getOrderByOrderNumber(String orderNumber) {
        log.info("Fetching order by order number: {}", orderNumber);
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with order number: " + orderNumber));
        return convertToDTO(order);
    }

    /**
     * Get all orders for a user
     */
    public Page<OrderDTO> getUserOrders(String userId, Pageable pageable) {
        log.info("Fetching orders for user: {}", userId);
        Page<Order> orders = orderRepository.findByUserId(userId, pageable);
        return orders.map(this::convertToDTO);
    }

    /**
     * Get orders by user and status
     */
    public Page<OrderDTO> getUserOrdersByStatus(String userId, OrderStatus status, Pageable pageable) {
        log.info("Fetching orders for user: {} with status: {}", userId, status);
        Page<Order> orders = orderRepository.findByUserIdAndStatus(userId, status, pageable);
        return orders.map(this::convertToDTO);
    }

    /**
     * Update order status
     */
    @Transactional
    public OrderDTO updateOrderStatus(Long orderId, OrderStatus newStatus) {
        log.info("Updating order {} status to: {}", orderId, newStatus);
        
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));

        // Validate status transition
        validateStatusTransition(order.getStatus(), newStatus);
        
        order.updateStatus(newStatus);
        Order updatedOrder = orderRepository.save(order);
        
        log.info("Order {} status updated to: {}", orderId, newStatus);
        return convertToDTO(updatedOrder);
    }

    /**
     * Cancel order
     */
    @Transactional
    public OrderDTO cancelOrder(Long orderId, String reason) {
        log.info("Cancelling order: {}", orderId);
        
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));

        // Check if order can be cancelled
        if (order.getStatus() == OrderStatus.DELIVERED || 
            order.getStatus() == OrderStatus.CANCELLED) {
            throw new OrderProcessingException("Cannot cancel order in " + order.getStatus() + " status");
        }

        // Process refund if payment was completed
        if (order.getPaymentStatus() == PaymentStatus.COMPLETED) {
            try {
                PaymentResponse refundResponse = paymentServiceClient.refundPayment(
                    order.getId().toString(),
                    order.getTotalAmount()
                );
                
                if (refundResponse != null && "SUCCESS".equals(refundResponse.getStatus())) {
                    order.setPaymentStatus(PaymentStatus.REFUNDED);
                    log.info("Refund processed for order: {}", order.getOrderNumber());
                } else {
                    throw new OrderProcessingException("Refund processing failed");
                }
            } catch (Exception e) {
                log.error("Refund failed for order: {}", order.getOrderNumber(), e);
                throw new OrderProcessingException("Refund processing failed: " + e.getMessage());
            }
        }

        order.updateStatus(OrderStatus.CANCELLED);
        Order cancelledOrder = orderRepository.save(order);
        
        log.info("Order cancelled: {}", order.getOrderNumber());
        return convertToDTO(cancelledOrder);
    }

    /**
     * Track order
     */
    public OrderTrackingDTO trackOrder(String orderNumber) {
        log.info("Tracking order: {}", orderNumber);
        
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with order number: " + orderNumber));

        return new OrderTrackingDTO(
            order.getOrderNumber(),
            order.getStatus(),
            order.getPaymentStatus(),
            order.getCreatedAt(),
            order.getPaidAt(),
            order.getShippedAt(),
            order.getDeliveredAt(),
            order.getCancelledAt(),
            order.getShippingAddress()
        );
    }

    /**
     * Auto-cancel pending orders older than configured timeout
     */
    @Transactional
    public void autoCancelPendingOrders() {
        log.info("Running auto-cancel job for pending orders");
        
        // Cancel orders pending for more than 24 hours
        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(24);
        List<Order> pendingOrders = orderRepository.findPendingOrdersOlderThan(cutoffTime);
        
        for (Order order : pendingOrders) {
            try {
                order.updateStatus(OrderStatus.CANCELLED);
                orderRepository.save(order);
                log.info("Auto-cancelled order: {}", order.getOrderNumber());
            } catch (Exception e) {
                log.error("Failed to auto-cancel order: {}", order.getOrderNumber(), e);
            }
        }
        
        log.info("Auto-cancel job completed. Cancelled {} orders", pendingOrders.size());
    }

    /**
     * Generate unique order number
     */
    private String generateOrderNumber() {
        return "ORD-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    /**
     * Calculate shipping cost based on subtotal
     */
    private BigDecimal calculateShippingCost(BigDecimal subtotal) {
        // Free shipping for orders above 1000
        if (subtotal.compareTo(new BigDecimal("1000")) >= 0) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal("50.00");
    }

    /**
     * Calculate tax (18% GST)
     */
    private BigDecimal calculateTax(BigDecimal subtotal) {
        return subtotal.multiply(new BigDecimal("0.18"));
    }

    /**
     * Validate status transition
     */
    private void validateStatusTransition(OrderStatus currentStatus, OrderStatus newStatus) {
        // Define valid transitions
        boolean isValid = switch (currentStatus) {
            case PENDING -> newStatus == OrderStatus.CONFIRMED || newStatus == OrderStatus.CANCELLED;
            case CONFIRMED -> newStatus == OrderStatus.PROCESSING || newStatus == OrderStatus.CANCELLED;
            case PROCESSING -> newStatus == OrderStatus.SHIPPED || newStatus == OrderStatus.CANCELLED;
            case SHIPPED -> newStatus == OrderStatus.OUT_FOR_DELIVERY || newStatus == OrderStatus.CANCELLED;
            case OUT_FOR_DELIVERY -> newStatus == OrderStatus.DELIVERED || newStatus == OrderStatus.FAILED;
            case DELIVERED -> false; // Cannot transition from delivered
            case CANCELLED -> false; // Cannot transition from cancelled
            case FAILED -> newStatus == OrderStatus.PROCESSING; // Can retry
            case RETURNED -> false; // Cannot transition from returned
		default -> throw new IllegalArgumentException("Unexpected value: " + currentStatus);
        };

        if (!isValid) {
            throw new OrderProcessingException(
                "Invalid status transition from " + currentStatus + " to " + newStatus
            );
        }
    }

    /**
     * Convert Order entity to DTO
     */
    private OrderDTO convertToDTO(Order order) {
        List<OrderItemDTO> itemDTOs = order.getItems().stream()
                .map(item -> new OrderItemDTO(
                    item.getId(),
                    item.getProductId(),
                    item.getProductName(),
                    item.getQuantity(),
                    item.getPrice(),
                    item.getSubtotal()
                ))
                .collect(Collectors.toList());

        return new OrderDTO(
            order.getId(),
            order.getOrderNumber(),
            order.getUserId(),
            itemDTOs,
            order.getSubtotal(),
            order.getTax(),
            order.getShippingCost(),
            order.getDiscountAmount(),
            order.getTotalAmount(),
            order.getStatus(),
            order.getPaymentStatus(),
            order.getShippingAddress(),
            order.getBillingAddress(),
            order.getCreatedAt(),
            order.getUpdatedAt(),
            order.getPaidAt(),
            order.getShippedAt(),
            order.getDeliveredAt(),
            order.getCancelledAt()
        );
    }
}

