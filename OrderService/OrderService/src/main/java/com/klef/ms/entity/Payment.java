package com.klef.ms.entity;

import java.time.LocalDateTime;
import jakarta.persistence.*;

@Entity
@Table(name = "payments")
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(name = "razorpay_order_id", unique = true)
    private String razorpayOrderId;

    @Column(name = "razorpay_payment_id")
    private String razorpayPaymentId;

    @Column(name = "razorpay_signature")
    private String razorpaySignature;

    @Column(nullable = false)
    private Double amount;

    @Column(nullable = false)
    private String currency;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus paymentStatus;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "signature_verified")
    private Boolean signatureVerified;

    public enum PaymentStatus { PENDING, SUCCESS, FAILED, REFUNDED }

    // Constructors
    public Payment() {}

    // Builder
    public static Builder builder() { return new Builder(); }
    public static class Builder {
        private Long id; private Order order; private String razorpayOrderId;
        private String razorpayPaymentId; private String razorpaySignature;
        private Double amount; private String currency;
        private PaymentStatus paymentStatus; private Boolean signatureVerified;
        public Builder id(Long id) { this.id = id; return this; }
        public Builder order(Order order) { this.order = order; return this; }
        public Builder razorpayOrderId(String v) { this.razorpayOrderId = v; return this; }
        public Builder razorpayPaymentId(String v) { this.razorpayPaymentId = v; return this; }
        public Builder razorpaySignature(String v) { this.razorpaySignature = v; return this; }
        public Builder amount(Double amount) { this.amount = amount; return this; }
        public Builder currency(String currency) { this.currency = currency; return this; }
        public Builder paymentStatus(PaymentStatus s) { this.paymentStatus = s; return this; }
        public Builder signatureVerified(Boolean v) { this.signatureVerified = v; return this; }
        public Payment build() {
            Payment p = new Payment();
            p.id = id; p.order = order; p.razorpayOrderId = razorpayOrderId;
            p.razorpayPaymentId = razorpayPaymentId; p.razorpaySignature = razorpaySignature;
            p.amount = amount; p.currency = currency; p.paymentStatus = paymentStatus;
            p.signatureVerified = signatureVerified;
            return p;
        }
    }

    // Getters
    public Long getId() { return id; }
    public Order getOrder() { return order; }
    public String getRazorpayOrderId() { return razorpayOrderId; }
    public String getRazorpayPaymentId() { return razorpayPaymentId; }
    public String getRazorpaySignature() { return razorpaySignature; }
    public Double getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public Boolean getSignatureVerified() { return signatureVerified; }

    // Setters
    public void setId(Long id) { this.id = id; }
    public void setOrder(Order order) { this.order = order; }
    public void setRazorpayOrderId(String v) { this.razorpayOrderId = v; }
    public void setRazorpayPaymentId(String v) { this.razorpayPaymentId = v; }
    public void setRazorpaySignature(String v) { this.razorpaySignature = v; }
    public void setAmount(Double amount) { this.amount = amount; }
    public void setCurrency(String currency) { this.currency = currency; }
    public void setPaymentStatus(PaymentStatus s) { this.paymentStatus = s; }
    public void setCreatedAt(LocalDateTime v) { this.createdAt = v; }
    public void setUpdatedAt(LocalDateTime v) { this.updatedAt = v; }
    public void setSignatureVerified(Boolean v) { this.signatureVerified = v; }

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now(); this.updatedAt = LocalDateTime.now();
        if (this.paymentStatus == null) this.paymentStatus = PaymentStatus.PENDING;
        if (this.currency == null) this.currency = "INR";
        if (this.signatureVerified == null) this.signatureVerified = false;
    }

    @PreUpdate
    public void preUpdate() { this.updatedAt = LocalDateTime.now(); }
}
