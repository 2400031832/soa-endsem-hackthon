package com.klef.ms.dto;

import com.klef.ms.entity.Order.OrderStatus;
import com.klef.ms.entity.Payment.PaymentStatus;
import java.time.LocalDateTime;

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
    private String razorpayOrderId;
    private PaymentStatus paymentStatus;

    public OrderResponse() {}

    // Builder
    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private Long id; private Long userId; private Long productId;
        private Integer quantity; private Double totalAmount;
        private OrderStatus orderStatus; private LocalDateTime createdAt;
        private LocalDateTime updatedAt; private String adminRemarks;
        private String razorpayOrderId; private PaymentStatus paymentStatus;
        public Builder id(Long id) { this.id = id; return this; }
        public Builder userId(Long v) { this.userId = v; return this; }
        public Builder productId(Long v) { this.productId = v; return this; }
        public Builder quantity(Integer v) { this.quantity = v; return this; }
        public Builder totalAmount(Double v) { this.totalAmount = v; return this; }
        public Builder orderStatus(OrderStatus v) { this.orderStatus = v; return this; }
        public Builder createdAt(LocalDateTime v) { this.createdAt = v; return this; }
        public Builder updatedAt(LocalDateTime v) { this.updatedAt = v; return this; }
        public Builder adminRemarks(String v) { this.adminRemarks = v; return this; }
        public Builder razorpayOrderId(String v) { this.razorpayOrderId = v; return this; }
        public Builder paymentStatus(PaymentStatus v) { this.paymentStatus = v; return this; }
        public OrderResponse build() {
            OrderResponse r = new OrderResponse();
            r.id = id; r.userId = userId; r.productId = productId;
            r.quantity = quantity; r.totalAmount = totalAmount;
            r.orderStatus = orderStatus; r.createdAt = createdAt;
            r.updatedAt = updatedAt; r.adminRemarks = adminRemarks;
            r.razorpayOrderId = razorpayOrderId; r.paymentStatus = paymentStatus;
            return r;
        }
    }

    // Getters & Setters
    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; } public void setUserId(Long v) { this.userId = v; }
    public Long getProductId() { return productId; } public void setProductId(Long v) { this.productId = v; }
    public Integer getQuantity() { return quantity; } public void setQuantity(Integer v) { this.quantity = v; }
    public Double getTotalAmount() { return totalAmount; } public void setTotalAmount(Double v) { this.totalAmount = v; }
    public OrderStatus getOrderStatus() { return orderStatus; } public void setOrderStatus(OrderStatus v) { this.orderStatus = v; }
    public LocalDateTime getCreatedAt() { return createdAt; } public void setCreatedAt(LocalDateTime v) { this.createdAt = v; }
    public LocalDateTime getUpdatedAt() { return updatedAt; } public void setUpdatedAt(LocalDateTime v) { this.updatedAt = v; }
    public String getAdminRemarks() { return adminRemarks; } public void setAdminRemarks(String v) { this.adminRemarks = v; }
    public String getRazorpayOrderId() { return razorpayOrderId; } public void setRazorpayOrderId(String v) { this.razorpayOrderId = v; }
    public PaymentStatus getPaymentStatus() { return paymentStatus; } public void setPaymentStatus(PaymentStatus v) { this.paymentStatus = v; }
}
