package com.apolo.orderflow.payment.entity;

import com.apolo.orderflow.payment.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;

@Entity
@Table(name = "payments")
@Getter
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID orderId;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private String paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    protected Payment() {
    }

    public Payment(
            UUID orderId,
            BigDecimal amount,
            String paymentMethod,
            PaymentStatus status
    ) {
        this.orderId = orderId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.createdAt = LocalDateTime.now(ZoneId.systemDefault());
    }

    public static Payment process(UUID orderId, BigDecimal amount, String paymentMethod) {
        PaymentStatus status = decide(amount, paymentMethod);
        return new Payment(orderId, amount, paymentMethod, status);
    }

    private static PaymentStatus decide(BigDecimal amount, String paymentMethod) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return PaymentStatus.REJECTED;
        }
        return PaymentStatus.APPROVED;
    }
}
