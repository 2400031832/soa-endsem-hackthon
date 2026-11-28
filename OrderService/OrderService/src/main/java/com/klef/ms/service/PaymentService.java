package com.klef.ms.service;

import com.klef.ms.dto.*;
import com.klef.ms.entity.Order.OrderStatus;

import java.util.List;

public interface PaymentService {
    PaymentInitiateResponse initiatePayment(PaymentInitiateRequest request);
    PaymentResponse verifyAndConfirmPayment(PaymentVerifyRequest request);
    List<PaymentResponse> getAllPayments();
    List<PaymentResponse> getPaymentsByUserId(Long userId);
    PaymentResponse getPaymentByOrderId(Long orderId);
    OrderResponse adminApproveOrRejectOrder(Long orderId, AdminOrderActionRequest action);
    List<OrderResponse> getOrdersAwaitingApproval();
    PaymentResponse mockPaymentSuccess(Long orderId);
    java.util.Map<String, String> getProductDownloadUrl(Long orderId);
}
