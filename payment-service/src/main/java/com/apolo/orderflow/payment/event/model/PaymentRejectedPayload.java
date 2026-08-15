package com.apolo.orderflow.payment.event.model;

import java.math.BigDecimal;
import java.util.UUID;

public record PaymentRejectedPayload(
        UUID paymentId,
        UUID orderId,
        BigDecimal amount
) {
}