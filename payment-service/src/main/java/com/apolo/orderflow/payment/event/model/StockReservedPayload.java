package com.apolo.orderflow.payment.event.model;

import java.util.List;

public record StockReservedPayload(
        List<ReservedItem> items
) {
}
