package com.klef.ms.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.klef.ms.entity.Payment;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByRazorpayOrderId(String razorpayOrderId);
    List<Payment> findByOrder_UserId(Long userId);
    List<Payment> findByPaymentStatus(Payment.PaymentStatus status);
    Optional<Payment> findByOrder_Id(Long orderId);
}
