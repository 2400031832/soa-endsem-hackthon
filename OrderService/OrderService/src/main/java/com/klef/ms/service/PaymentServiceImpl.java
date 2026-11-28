package com.klef.ms.service;

import java.util.List;
import java.util.stream.Collectors;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.klef.ms.dto.*;
import com.klef.ms.entity.Order;
import com.klef.ms.entity.Order.OrderStatus;
import com.klef.ms.entity.Payment;
import com.klef.ms.entity.Payment.PaymentStatus;
import com.klef.ms.exception.ResourceNotFoundException;
import com.klef.ms.repository.OrderRepository;
import com.klef.ms.repository.PaymentRepository;
import com.klef.ms.client.ProductClient;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class PaymentServiceImpl implements PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentServiceImpl.class);

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final ProductClient productClient;

    public PaymentServiceImpl(PaymentRepository paymentRepository, OrderRepository orderRepository, ProductClient productClient) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.productClient = productClient;
    }

    @Value("${razorpay.key.id}")
    private String razorpayKeyId;

    @Value("${razorpay.key.secret}")
    private String razorpayKeySecret;

    @Override
    @Transactional
    public PaymentInitiateResponse initiatePayment(PaymentInitiateRequest request) {
        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + request.getOrderId()));

        // Prevent double-payment: check if a successful payment already exists
        paymentRepository.findByOrder_Id(order.getId()).ifPresent(existingPayment -> {
            if (existingPayment.getPaymentStatus() == PaymentStatus.SUCCESS) {
                throw new IllegalStateException("Order already paid successfully.");
            }
        });

        try {
            RazorpayClient razorpayClient = new RazorpayClient(razorpayKeyId, razorpayKeySecret);

            // Amount in smallest currency unit (paise for INR)
            long amountInPaise = Math.round(order.getTotalAmount() * 100);
            String currency = (request.getCurrency() != null) ? request.getCurrency() : "INR";

            JSONObject orderRequest = new JSONObject();
            orderRequest.put("amount", amountInPaise);
            orderRequest.put("currency", currency);
            orderRequest.put("receipt", "order_" + order.getId());
            orderRequest.put("payment_capture", 1);

            com.razorpay.Order razorpayOrder = razorpayClient.orders.create(orderRequest);
            String razorpayOrderId = razorpayOrder.get("id");

            // Save or update payment record
            Payment payment = paymentRepository.findByOrder_Id(order.getId())
                    .orElse(Payment.builder().order(order).build());
            payment.setRazorpayOrderId(razorpayOrderId);
            payment.setAmount(order.getTotalAmount());
            payment.setCurrency(currency);
            payment.setPaymentStatus(PaymentStatus.PENDING);
            payment.setSignatureVerified(false);
            paymentRepository.save(payment);

            order.setOrderStatus(OrderStatus.PENDING_PAYMENT);
            orderRepository.save(order);

            return PaymentInitiateResponse.builder()
                    .razorpayOrderId(razorpayOrderId)
                    .orderId(order.getId())
                    .amount(order.getTotalAmount())
                    .currency(currency)
                    .keyId(razorpayKeyId)
                    .build();

        } catch (RazorpayException e) {
            log.error("Razorpay order creation failed: {}", e.getMessage());
            throw new RuntimeException("Failed to create Razorpay order: " + e.getMessage());
        }
    }

    @Override
    @Transactional
    public PaymentResponse verifyAndConfirmPayment(PaymentVerifyRequest request) {
        Payment payment = paymentRepository.findByRazorpayOrderId(request.getRazorpayOrderId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment not found for Razorpay Order ID: " + request.getRazorpayOrderId()));

        // Backend HMAC-SHA256 signature verification
        boolean isValid = verifySignature(
                request.getRazorpayOrderId(),
                request.getRazorpayPaymentId(),
                request.getRazorpaySignature());

        if (!isValid) {
            payment.setPaymentStatus(PaymentStatus.FAILED);
            payment.setSignatureVerified(false);
            paymentRepository.save(payment);
            throw new SecurityException("Payment signature verification failed. Possible fraud attempt.");
        }

        // Signature valid — update payment
        payment.setRazorpayPaymentId(request.getRazorpayPaymentId());
        payment.setRazorpaySignature(request.getRazorpaySignature());
        payment.setPaymentStatus(PaymentStatus.SUCCESS);
        payment.setSignatureVerified(true);
        paymentRepository.save(payment);

        // Update order status to AWAITING_ADMIN_APPROVAL
        Order order = payment.getOrder();
        order.setOrderStatus(OrderStatus.AWAITING_ADMIN_APPROVAL);
        orderRepository.save(order);

        log.info("Payment verified successfully for Order ID: {}", order.getId());
        return mapPaymentToResponse(payment);
    }

    @Override
    @Transactional
    public OrderResponse adminApproveOrRejectOrder(Long orderId, AdminOrderActionRequest action) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        // Ensure payment is verified before allowing admin approval
        Payment payment = paymentRepository.findByOrder_Id(orderId)
                .orElseThrow(() -> new IllegalStateException("No payment record found for order: " + orderId));

        if (payment.getPaymentStatus() != PaymentStatus.SUCCESS || !Boolean.TRUE.equals(payment.getSignatureVerified())) {
            throw new IllegalStateException("Cannot approve order: payment not verified.");
        }

        if ("APPROVE".equalsIgnoreCase(action.getAction())) {
            order.setOrderStatus(OrderStatus.CONFIRMED);
        } else if ("REJECT".equalsIgnoreCase(action.getAction())) {
            order.setOrderStatus(OrderStatus.REJECTED);
        } else {
            throw new IllegalArgumentException("Invalid action. Use 'APPROVE' or 'REJECT'.");
        }

        order.setAdminRemarks(action.getRemarks());
        Order saved = orderRepository.save(order);
        return mapOrderToResponse(saved, payment);
    }

    @Override
    public List<PaymentResponse> getAllPayments() {
        return paymentRepository.findAll().stream()
                .map(this::mapPaymentToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<PaymentResponse> getPaymentsByUserId(Long userId) {
        return paymentRepository.findByOrder_UserId(userId).stream()
                .map(this::mapPaymentToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public PaymentResponse getPaymentByOrderId(Long orderId) {
        Payment payment = paymentRepository.findByOrder_Id(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("No payment found for order: " + orderId));
        return mapPaymentToResponse(payment);
    }

    @Override
    public List<OrderResponse> getOrdersAwaitingApproval() {
        return orderRepository.findByOrderStatus(OrderStatus.AWAITING_ADMIN_APPROVAL).stream()
                .map(order -> {
                    Payment payment = paymentRepository.findByOrder_Id(order.getId()).orElse(null);
                    return mapOrderToResponse(order, payment);
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public PaymentResponse mockPaymentSuccess(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        Payment payment = paymentRepository.findByOrder_Id(orderId)
                .orElse(Payment.builder().order(order).build());

        payment.setRazorpayOrderId("order_MOCK_" + orderId);
        payment.setRazorpayPaymentId("pay_MOCK_" + System.currentTimeMillis());
        payment.setRazorpaySignature("mock_signature_verified");
        payment.setAmount(order.getTotalAmount());
        payment.setCurrency("INR");
        payment.setPaymentStatus(PaymentStatus.SUCCESS);
        payment.setSignatureVerified(true);
        paymentRepository.save(payment);

        order.setOrderStatus(OrderStatus.AWAITING_ADMIN_APPROVAL);
        orderRepository.save(order);

        log.info("[TEST MODE] Mock payment success for Order ID: {}", orderId);
        return mapPaymentToResponse(payment);
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private boolean verifySignature(String razorpayOrderId, String razorpayPaymentId, String signature) {
        try {
            String payload = razorpayOrderId + "|" + razorpayPaymentId;
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec(razorpayKeySecret.getBytes("UTF-8"), "HmacSHA256");
            mac.init(secretKey);
            byte[] hash = mac.doFinal(payload.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString().equals(signature);
        } catch (Exception e) {
            log.error("Signature verification error: {}", e.getMessage());
            return false;
        }
    }

    private PaymentResponse mapPaymentToResponse(Payment payment) {
        return PaymentResponse.builder()
                .id(payment.getId())
                .orderId(payment.getOrder().getId())
                .userId(payment.getOrder().getUserId())
                .productId(payment.getOrder().getProductId())
                .razorpayOrderId(payment.getRazorpayOrderId())
                .razorpayPaymentId(payment.getRazorpayPaymentId())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .paymentStatus(payment.getPaymentStatus())
                .signatureVerified(payment.getSignatureVerified())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build();
    }

    private OrderResponse mapOrderToResponse(Order order, Payment payment) {
        return OrderResponse.builder()
                .id(order.getId())
                .userId(order.getUserId())
                .productId(order.getProductId())
                .quantity(order.getQuantity())
                .totalAmount(order.getTotalAmount())
                .orderStatus(order.getOrderStatus())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .adminRemarks(order.getAdminRemarks())
                .razorpayOrderId(payment != null ? payment.getRazorpayOrderId() : null)
                .paymentStatus(payment != null ? payment.getPaymentStatus() : null)
                .build();
    }

    @Override
    public java.util.Map<String, String> getProductDownloadUrl(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));

        if (order.getOrderStatus() != OrderStatus.CONFIRMED) {
            throw new IllegalStateException("Product is only accessible after payment is confirmed. Current status: " + order.getOrderStatus());
        }

        ProductResponse product = productClient.getProductById(order.getProductId());

        java.util.Map<String, String> response = new java.util.LinkedHashMap<>();
        response.put("orderId", String.valueOf(orderId));
        response.put("productId", String.valueOf(order.getProductId()));
        response.put("productName", product.getName());
        response.put("fileUrl", product.getFileUrl() != null ? product.getFileUrl() : "No download URL set for this product");
        response.put("status", "CONFIRMED");
        return response;
    }
}
