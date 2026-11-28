package com.klef.ms.dto;

import com.klef.ms.entity.Order.OrderStatus;
import com.klef.ms.entity.Payment.PaymentStatus;
import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderResponse {
    private Long id;
    private Long userId;
    private Long productId;
    private Integer quantity;
    private Double totalAmount;
    private OrderStatus orderStatus;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String adminRemarks;
    // Payment info (optional, included when available)
    private String razorpayOrderId;
    private PaymentStatus paymentStatus;
}
