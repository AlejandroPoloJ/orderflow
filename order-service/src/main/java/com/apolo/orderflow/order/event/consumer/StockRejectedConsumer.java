package com.apolo.orderflow.order.event.consumer;

import com.apolo.orderflow.order.event.model.StockRejectedEvent;
import com.apolo.orderflow.order.service.OrderService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class StockRejectedConsumer {

    private final OrderService orderService;

    public StockRejectedConsumer(OrderService orderService) {
        this.orderService = orderService;
    }

    @KafkaListener(
            topics = "stock.rejected",
            containerFactory = "stockRejectedKafkaListenerContainerFactory"
    )
    public void consume(StockRejectedEvent event) {
        orderService.cancelOrder(event.correlationId());
    }
}
