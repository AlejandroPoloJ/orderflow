package com.apolo.orderflow.inventory.event.model;

public record ReservedItem(
        String productId,
        Integer quantity
) {
}
