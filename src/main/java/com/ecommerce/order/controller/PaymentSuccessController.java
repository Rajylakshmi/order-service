package com.ecommerce.order.controller;

import com.ecommerce.order.dto.OrderDTO;
import com.ecommerce.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller to handle payment success/failure responses
 */
@RestController
@RequiredArgsConstructor
@Slf4j
public class PaymentSuccessController {

    private final OrderService orderService;

    @GetMapping("/order-success")
    public ResponseEntity<Map<String, Object>> orderSuccess(@RequestParam("orderId") String orderId) {
        try {
            // Extract order ID from reference (e.g., "order_64" -> "64")
            String orderIdStr = orderId.replace("order_", "");
            Long id = Long.parseLong(orderIdStr);
            
            OrderDTO order = orderService.getOrder(id);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Payment completed successfully!");
            response.put("order", order);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("Error loading order", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Order not found");
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/payment-failed")
    public ResponseEntity<Map<String, Object>> paymentFailed(@RequestParam("orderId") String orderId) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", "Payment failed");
        response.put("orderId", orderId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/payment-error")
    public ResponseEntity<Map<String, Object>> paymentError(@RequestParam("orderId") String orderId) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", "Payment processing error");
        response.put("orderId", orderId);
        return ResponseEntity.ok(response);
    }
}
