package com.apolo.orderflow.payment.event.model;

import java.time.Instant;
import java.util.UUID;

public record PaymentApprovedEvent(
        UUID eventId,
        String eventType,
        UUID correlationId,
        Instant occurredAt,
        PaymentApprovedPayload payload
) {
}