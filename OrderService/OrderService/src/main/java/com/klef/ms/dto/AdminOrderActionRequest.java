package com.klef.ms.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AdminOrderActionRequest {
    private String action;   // "APPROVE" or "REJECT"
    private String remarks;
}
