package com.apolo.orderflow.order.event.model;

import java.util.List;

public record StockReservedPayload(
        List<ReservedItem> items
) {
}
