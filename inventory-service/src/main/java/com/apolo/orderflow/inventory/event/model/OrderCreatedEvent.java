package com.apolo.orderflow.inventory.event.model;

import java.time.Instant;
import java.util.UUID;

public record OrderCreatedEvent(
        UUID eventId,
        String eventType,
        UUID correlationId,
        Instant occurredAt,
        OrderCreatedPayload payload
) {
}