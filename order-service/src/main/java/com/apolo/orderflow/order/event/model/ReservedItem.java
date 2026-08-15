package com.apolo.orderflow.order.event.model;

public record ReservedItem(
        String productId,
        Integer quantity
) {
}
