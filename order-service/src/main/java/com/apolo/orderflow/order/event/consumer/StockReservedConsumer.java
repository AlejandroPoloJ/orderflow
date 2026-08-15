package com.apolo.orderflow.order.event.consumer;

import com.apolo.orderflow.order.event.model.StockReservedEvent;
import com.apolo.orderflow.order.service.OrderService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class StockReservedConsumer {

    private final OrderService orderService;

    public StockReservedConsumer(OrderService orderService) {
        this.orderService = orderService;
    }

    @KafkaListener(
            topics = "stock.reserved",
            containerFactory = "stockReservedKafkaListenerContainerFactory"
    )
    public void consume(StockReservedEvent event) {
        orderService.reserveStock(event.correlationId());
    }
}
