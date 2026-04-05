package com.ecommerce.order.controller;

import com.ecommerce.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.view.RedirectView;

/**
 * Controller to handle Razorpay payment callbacks
 * After payment, Razorpay redirects user here with payment details
 */
@Controller
@RequestMapping("/payment-success")
@RequiredArgsConstructor
@Slf4j
public class PaymentCallbackController {

    private final OrderService orderService;

    /**
     * Handle successful payment callback from Razorpay
     * URL: http://localhost:8085/payment-success?razorpay_payment_id=xxx&razorpay_payment_link_id=xxx&...
     */
    @GetMapping
    public RedirectView handlePaymentSuccess(
            @RequestParam("razorpay_payment_id") String paymentId,
            @RequestParam("razorpay_payment_link_id") String paymentLinkId,
            @RequestParam("razorpay_payment_link_reference_id") String referenceId,
            @RequestParam("razorpay_payment_link_status") String status,
            @RequestParam("razorpay_signature") String signature) {
        
        log.info("Payment callback received - Payment ID: {}, Link ID: {}, Status: {}, Reference ID: {}",
                 paymentId, paymentLinkId, status, referenceId);
        
        try {
            // Update order status based on payment
            if ("paid".equals(status)) {
                orderService.handlePaymentCallback(paymentLinkId, paymentId, signature);
                log.info("Order updated successfully for payment link: {}", paymentLinkId);
                
                // Redirect to Order Service success page
                return new RedirectView("/order-success?orderId=" + referenceId);
            } else {
                log.warn("Payment not successful. Status: {}", status);
                return new RedirectView("/payment-failed?orderId=" + referenceId);
            }
            
        } catch (Exception e) {
            log.error("Error processing payment callback", e);
            return new RedirectView("/payment-error?orderId=" + referenceId);
        }
    }
}

