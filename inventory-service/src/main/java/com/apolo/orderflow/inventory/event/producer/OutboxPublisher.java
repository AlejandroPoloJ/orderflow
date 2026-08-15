package com.apolo.orderflow.inventory.event.producer;

import com.apolo.orderflow.inventory.entity.OutboxEvent;
import com.apolo.orderflow.inventory.repository.OutboxEventRepository;
import jakarta.transaction.Transactional;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.ExecutionException;

@Component
public class OutboxPublisher {

    private final OutboxEventRepository outboxEventRepository;
    private final InventoryEventProducer inventoryEventProducer;

    public OutboxPublisher(
            OutboxEventRepository outboxEventRepository,
            InventoryEventProducer inventoryEventProducer
    ) {
        this.outboxEventRepository = outboxEventRepository;
        this.inventoryEventProducer = inventoryEventProducer;
    }

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void publishPendingEvents() {

        List<OutboxEvent> events =
                outboxEventRepository
                        .findTop100ByPublishedFalseOrderByOccurredAtAsc();

        for (OutboxEvent event : events) {
            inventoryEventProducer.publish(event);
        }
    }
}
