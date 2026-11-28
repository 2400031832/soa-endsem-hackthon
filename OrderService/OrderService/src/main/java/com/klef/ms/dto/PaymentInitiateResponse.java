package com.klef.ms.dto;

public class PaymentInitiateResponse {
    private String razorpayOrderId;
    private Long orderId;
    private Double amount;
    private String currency;
    private String keyId;
    public PaymentInitiateResponse() {}
    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private String razorpayOrderId; private Long orderId; private Double amount;
        private String currency; private String keyId;
        public Builder razorpayOrderId(String v) { this.razorpayOrderId = v; return this; }
        public Builder orderId(Long v) { this.orderId = v; return this; }
        public Builder amount(Double v) { this.amount = v; return this; }
        public Builder currency(String v) { this.currency = v; return this; }
        public Builder keyId(String v) { this.keyId = v; return this; }
        public PaymentInitiateResponse build() {
            PaymentInitiateResponse r = new PaymentInitiateResponse();
            r.razorpayOrderId = razorpayOrderId; r.orderId = orderId; r.amount = amount;
            r.currency = currency; r.keyId = keyId; return r;
        }
    }
    public String getRazorpayOrderId() { return razorpayOrderId; } public void setRazorpayOrderId(String v) { this.razorpayOrderId = v; }
    public Long getOrderId() { return orderId; } public void setOrderId(Long v) { this.orderId = v; }
    public Double getAmount() { return amount; } public void setAmount(Double v) { this.amount = v; }
    public String getCurrency() { return currency; } public void setCurrency(String v) { this.currency = v; }
    public String getKeyId() { return keyId; } public void setKeyId(String v) { this.keyId = v; }
}
