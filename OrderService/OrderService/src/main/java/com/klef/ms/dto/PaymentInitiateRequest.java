package com.klef.ms.dto;

import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PaymentInitiateRequest {
    private Long orderId;    // our DB order ID
    private String currency; // INR default
}
