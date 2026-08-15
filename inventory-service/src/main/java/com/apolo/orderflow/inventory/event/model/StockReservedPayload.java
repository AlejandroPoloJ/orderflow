package com.apolo.orderflow.inventory.event.model;

import java.util.List;

public record StockReservedPayload(
        List<ReservedItem> items
) {
}
