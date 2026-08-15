package com.apolo.orderflow.payment.event.model;

import java.time.Instant;
import java.util.UUID;

public record StockReservedEvent(
        UUID eventId,
        String eventType,
        UUID correlationId,
        Instant occurredAt,
        StockReservedPayload payload
) {
}
