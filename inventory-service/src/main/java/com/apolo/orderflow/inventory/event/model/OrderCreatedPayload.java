package com.apolo.orderflow.inventory.event.model;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record OrderCreatedPayload(
        UUID orderId,
        String customerId,
        List<OrderCreatedItem> items,
        BigDecimal totalAmount
) {
}
