package com.klef.ms.dto;

import com.klef.ms.entity.Payment.PaymentStatus;
import java.time.LocalDateTime;

public class PaymentResponse {
    private Long id; private Long orderId; private Long userId; private Long productId;
    private String razorpayOrderId; private String razorpayPaymentId;
    private Double amount; private String currency;
    private PaymentStatus paymentStatus; private Boolean signatureVerified;
    private LocalDateTime createdAt; private LocalDateTime updatedAt;

    public PaymentResponse() {}
    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private Long id; private Long orderId; private Long userId; private Long productId;
        private String razorpayOrderId; private String razorpayPaymentId;
        private Double amount; private String currency;
        private PaymentStatus paymentStatus; private Boolean signatureVerified;
        private LocalDateTime createdAt; private LocalDateTime updatedAt;
        public Builder id(Long v) { this.id = v; return this; }
        public Builder orderId(Long v) { this.orderId = v; return this; }
        public Builder userId(Long v) { this.userId = v; return this; }
        public Builder productId(Long v) { this.productId = v; return this; }
        public Builder razorpayOrderId(String v) { this.razorpayOrderId = v; return this; }
        public Builder razorpayPaymentId(String v) { this.razorpayPaymentId = v; return this; }
        public Builder amount(Double v) { this.amount = v; return this; }
        public Builder currency(String v) { this.currency = v; return this; }
        public Builder paymentStatus(PaymentStatus v) { this.paymentStatus = v; return this; }
        public Builder signatureVerified(Boolean v) { this.signatureVerified = v; return this; }
        public Builder createdAt(LocalDateTime v) { this.createdAt = v; return this; }
        public Builder updatedAt(LocalDateTime v) { this.updatedAt = v; return this; }
        public PaymentResponse build() {
            PaymentResponse r = new PaymentResponse();
            r.id=id; r.orderId=orderId; r.userId=userId; r.productId=productId;
            r.razorpayOrderId=razorpayOrderId; r.razorpayPaymentId=razorpayPaymentId;
            r.amount=amount; r.currency=currency; r.paymentStatus=paymentStatus;
            r.signatureVerified=signatureVerified; r.createdAt=createdAt; r.updatedAt=updatedAt;
            return r;
        }
    }
    public Long getId() { return id; } public void setId(Long v) { this.id = v; }
    public Long getOrderId() { return orderId; } public void setOrderId(Long v) { this.orderId = v; }
    public Long getUserId() { return userId; } public void setUserId(Long v) { this.userId = v; }
    public Long getProductId() { return productId; } public void setProductId(Long v) { this.productId = v; }
    public String getRazorpayOrderId() { return razorpayOrderId; } public void setRazorpayOrderId(String v) { this.razorpayOrderId = v; }
    public String getRazorpayPaymentId() { return razorpayPaymentId; } public void setRazorpayPaymentId(String v) { this.razorpayPaymentId = v; }
    public Double getAmount() { return amount; } public void setAmount(Double v) { this.amount = v; }
    public String getCurrency() { return currency; } public void setCurrency(String v) { this.currency = v; }
    public PaymentStatus getPaymentStatus() { return paymentStatus; } public void setPaymentStatus(PaymentStatus v) { this.paymentStatus = v; }
    public Boolean getSignatureVerified() { return signatureVerified; } public void setSignatureVerified(Boolean v) { this.signatureVerified = v; }
    public LocalDateTime getCreatedAt() { return createdAt; } public void setCreatedAt(LocalDateTime v) { this.createdAt = v; }
    public LocalDateTime getUpdatedAt() { return updatedAt; } public void setUpdatedAt(LocalDateTime v) { this.updatedAt = v; }
}
