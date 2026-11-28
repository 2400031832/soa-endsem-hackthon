package com.klef.ms.dto;

import com.klef.ms.entity.Payment.PaymentStatus;
import lombok.*;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentResponse {
    private Long id;
    private Long orderId;
    private Long userId;
    private Long productId;
    private String razorpayOrderId;
    private String razorpayPaymentId;
    private Double amount;
    private String currency;
    private PaymentStatus paymentStatus;
    private Boolean signatureVerified;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
