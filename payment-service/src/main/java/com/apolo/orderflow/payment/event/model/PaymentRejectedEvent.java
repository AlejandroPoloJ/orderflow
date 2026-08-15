package com.apolo.orderflow.payment.event.model;

import java.time.Instant;
import java.util.UUID;

public record PaymentRejectedEvent(
        UUID eventId,
        String eventType,
        UUID correlationId,
        Instant occurredAt,
        PaymentRejectedPayload payload
) {
}
