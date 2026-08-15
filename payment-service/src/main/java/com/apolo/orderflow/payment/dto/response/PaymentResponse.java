package com.apolo.orderflow.payment.dto.response;

import com.apolo.orderflow.payment.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record PaymentResponse(
        UUID id,
        UUID orderId,
        BigDecimal amount,
        String paymentMethod,
        PaymentStatus status,
        LocalDateTime createdAt
) {
}