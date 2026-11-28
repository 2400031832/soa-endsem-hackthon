package com.klef.ms.dto;

public class PaymentInitiateRequest {
    private Long orderId;
    private String currency;
    public PaymentInitiateRequest() {}
    public Long getOrderId() { return orderId; } public void setOrderId(Long v) { this.orderId = v; }
    public String getCurrency() { return currency; } public void setCurrency(String v) { this.currency = v; }
}
