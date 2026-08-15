package com.apolo.orderflow.payment.exception;

import java.util.UUID;

public class OrderPaymentContextNotFoundException extends RuntimeException {

    public OrderPaymentContextNotFoundException(UUID orderId) {
        super("No se encontró contexto de pago para la orden: " + orderId);
    }
}