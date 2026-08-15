package com.apolo.orderflow.payment.repository;

import com.apolo.orderflow.payment.entity.Payment;
import com.apolo.orderflow.payment.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    boolean existsByOrderIdAndStatus(
            UUID orderId,
            PaymentStatus status
    );

    List<Payment> findByOrderId(UUID orderId);
}
