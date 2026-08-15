package com.apolo.orderflow.inventory.event.model;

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