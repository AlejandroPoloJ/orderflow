package com.apolo.orderflow.inventory.dto.response;

import java.util.UUID;

public record StockResponse(
        UUID id,
        String productId,
        String productName,
        Integer availableQuantity,
        Integer reservedQuantity
) {
}