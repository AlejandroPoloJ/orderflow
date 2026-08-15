package com.apolo.orderflow.payment.event.consumer;

import com.apolo.orderflow.payment.event.model.OrderCreatedEvent;
import com.apolo.orderflow.payment.event.model.StockReservedEvent;
import com.apolo.orderflow.payment.service.OrderPaymentContextService;
import com.apolo.orderflow.payment.service.PaymentService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class StockReservedConsumer {

    private final PaymentService paymentService;
    private final OrderPaymentContextService orderPaymentContextService;

    public StockReservedConsumer(PaymentService paymentService, OrderPaymentContextService orderPaymentContextService) {
        this.paymentService = paymentService;
        this.orderPaymentContextService = orderPaymentContextService;
    }

    @KafkaListener(
            topics = "stock.reserved",
            containerFactory = "stockReservedKafkaListenerContainerFactory"
    )
    public void consume(StockReservedEvent event) {

        paymentService.processPayment(event);
    }

    @KafkaListener(
            topics = "order.created",
            containerFactory = "orderCreatedKafkaListenerContainerFactory"
    )
    public void consume(OrderCreatedEvent event) {
        orderPaymentContextService.save(event.payload());
    }
}
