package com.klef.ms.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "orders")
public class Order 
{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long productId;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private Double totalAmount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus orderStatus;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "admin_remarks")
    private String adminRemarks;

    public enum OrderStatus {
        PENDING_PAYMENT, PAYMENT_VERIFIED, AWAITING_ADMIN_APPROVAL,
        CONFIRMED, REJECTED, PROCESSING, SHIPPED, DELIVERED, CANCELLED
    }

    // Constructors
    public Order() {}

    public Order(Long id, Long userId, Long productId, Integer quantity, Double totalAmount,
                 OrderStatus orderStatus, LocalDateTime createdAt, LocalDateTime updatedAt, String adminRemarks) {
        this.id = id; this.userId = userId; this.productId = productId;
        this.quantity = quantity; this.totalAmount = totalAmount;
        this.orderStatus = orderStatus; this.createdAt = createdAt;
        this.updatedAt = updatedAt; this.adminRemarks = adminRemarks;
    }

    // Builder
    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private Long id; private Long userId; private Long productId;
        private Integer quantity; private Double totalAmount;
        private OrderStatus orderStatus; private LocalDateTime createdAt;
        private LocalDateTime updatedAt; private String adminRemarks;
        public Builder id(Long id) { this.id = id; return this; }
        public Builder userId(Long userId) { this.userId = userId; return this; }
        public Builder productId(Long productId) { this.productId = productId; return this; }
        public Builder quantity(Integer quantity) { this.quantity = quantity; return this; }
        public Builder totalAmount(Double totalAmount) { this.totalAmount = totalAmount; return this; }
        public Builder orderStatus(OrderStatus orderStatus) { this.orderStatus = orderStatus; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public Builder updatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; return this; }
        public Builder adminRemarks(String adminRemarks) { this.adminRemarks = adminRemarks; return this; }
        public Order build() {
            return new Order(id, userId, productId, quantity, totalAmount, orderStatus, createdAt, updatedAt, adminRemarks);
        }
    }

    // Getters
    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Long getProductId() { return productId; }
    public Integer getQuantity() { return quantity; }
    public Double getTotalAmount() { return totalAmount; }
    public OrderStatus getOrderStatus() { return orderStatus; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public String getAdminRemarks() { return adminRemarks; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setUserId(Long userId) { this.userId = userId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public void setTotalAmount(Double totalAmount) { this.totalAmount = totalAmount; }
    public void setOrderStatus(OrderStatus orderStatus) { this.orderStatus = orderStatus; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public void setAdminRemarks(String adminRemarks) { this.adminRemarks = adminRemarks; }

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.orderStatus == null) this.orderStatus = OrderStatus.PENDING_PAYMENT;
    }

    @PreUpdate
    public void preUpdate() { this.updatedAt = LocalDateTime.now(); }
}
