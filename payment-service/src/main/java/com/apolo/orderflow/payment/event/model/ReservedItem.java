package com.apolo.orderflow.payment.event.model;

public record ReservedItem(
        String productId,
        Integer quantity
) {
}
