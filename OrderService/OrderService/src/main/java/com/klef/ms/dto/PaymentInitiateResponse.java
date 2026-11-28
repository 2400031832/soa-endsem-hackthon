package com.klef.ms.dto;

import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentInitiateResponse {
    private String razorpayOrderId;
    private Long   orderId;
    private Double amount;
    private String currency;
    private String keyId;      // Razorpay public key (safe to send to frontend)
}
