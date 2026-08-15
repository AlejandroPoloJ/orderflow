package com.apolo.orderflow.inventory.event.consumer;

import com.apolo.orderflow.inventory.event.model.OrderCreatedEvent;
import com.apolo.orderflow.inventory.service.InventoryService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class OrderCreatedConsumer {

    private final InventoryService inventoryService;

    public OrderCreatedConsumer(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @KafkaListener(
            topics = "order.created",
            groupId = "inventory-service"
    )
    public void consume(OrderCreatedEvent event) {

        inventoryService.reserveStock(event);
    }
}