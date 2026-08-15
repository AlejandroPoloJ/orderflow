package com.apolo.orderflow.payment.event.model;

import java.math.BigDecimal;

public record OrderCreatedItem(
        String productId,
        Integer quantity,
        BigDecimal unitPrice
) {
}
