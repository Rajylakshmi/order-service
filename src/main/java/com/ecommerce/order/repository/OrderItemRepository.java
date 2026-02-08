package com.ecommerce.order.repository;

import com.ecommerce.order.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for OrderItem entity
 */
@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    /**
     * Find all items in an order
     */
    List<OrderItem> findByOrderId(Long orderId);

    /**
     * Find items by product ID
     */
    List<OrderItem> findByProductId(String productId);

    /**
     * Delete all items in an order
     */
    void deleteByOrderId(Long orderId);
}

