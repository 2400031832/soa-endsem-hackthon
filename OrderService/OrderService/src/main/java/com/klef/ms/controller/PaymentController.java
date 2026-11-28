package com.klef.ms.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.klef.ms.dto.*;
import com.klef.ms.service.PaymentService;

@RestController
@RequestMapping("/payment")
@CrossOrigin(origins = "*")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /**
     * Step 1: Buyer initiates payment — creates Razorpay order on backend
     * POST /payment/initiate
     */
    @PostMapping("/initiate")
    public ResponseEntity<PaymentInitiateResponse> initiatePayment(
            @RequestBody PaymentInitiateRequest request) {
        return ResponseEntity.ok(paymentService.initiatePayment(request));
    }

    /**
     * Step 2: Verify Razorpay payment signature on backend (never trust frontend)
     * POST /payment/verify
     */
    @PostMapping("/verify")
    public ResponseEntity<PaymentResponse> verifyPayment(
            @RequestBody PaymentVerifyRequest request) {
        return ResponseEntity.ok(paymentService.verifyAndConfirmPayment(request));
    }

    /**
     * Buyer: get my payment history
     * GET /payment/user/{userId}
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<PaymentResponse>> getPaymentsByUser(@PathVariable Long userId) {
        return ResponseEntity.ok(paymentService.getPaymentsByUserId(userId));
    }

    /**
     * Buyer: get my orders with payment status
     * GET /payment/buyer/{userId}/orders
     */
    @GetMapping("/buyer/{userId}/orders")
    public ResponseEntity<List<PaymentResponse>> getBuyerOrders(@PathVariable Long userId) {
        return ResponseEntity.ok(paymentService.getPaymentsByUserId(userId));
    }

    /**
     * Get payment details by order
     * GET /payment/order/{orderId}
     */
    @GetMapping("/order/{orderId}")
    public ResponseEntity<PaymentResponse> getPaymentByOrder(@PathVariable Long orderId) {
        return ResponseEntity.ok(paymentService.getPaymentByOrderId(orderId));
    }

    /**
     * Admin: get all payment transactions
     * GET /payment/admin/all
     */
    @GetMapping("/admin/all")
    public ResponseEntity<List<PaymentResponse>> getAllPayments() {
        return ResponseEntity.ok(paymentService.getAllPayments());
    }

    /**
     * Admin: get orders awaiting approval
     * GET /payment/admin/pending-approval
     */
    @GetMapping("/admin/pending-approval")
    public ResponseEntity<List<OrderResponse>> getOrdersAwaitingApproval() {
        return ResponseEntity.ok(paymentService.getOrdersAwaitingApproval());
    }

    /**
     * Admin: approve or reject an order
     * POST /payment/admin/order/{orderId}/action
     */
    @PostMapping("/admin/order/{orderId}/action")
    public ResponseEntity<OrderResponse> adminOrderAction(
            @PathVariable Long orderId,
            @RequestBody AdminOrderActionRequest request) {
        return ResponseEntity.ok(paymentService.adminApproveOrRejectOrder(orderId, request));
    }

    /**
     * TEST MODE ONLY: Mock a successful payment without Razorpay keys
     * POST /payment/test/mock-success/{orderId}
     */
    @PostMapping("/test/mock-success/{orderId}")
    public ResponseEntity<PaymentResponse> mockPaymentSuccess(@PathVariable Long orderId) {
        return ResponseEntity.ok(paymentService.mockPaymentSuccess(orderId));
    }

    /**
     * Get product download URL after payment is confirmed
     * GET /payment/order/{orderId}/download
     */
    @GetMapping("/order/{orderId}/download")
    public ResponseEntity<?> getDownloadUrl(@PathVariable Long orderId) {
        return ResponseEntity.ok(paymentService.getProductDownloadUrl(orderId));
    }
}
