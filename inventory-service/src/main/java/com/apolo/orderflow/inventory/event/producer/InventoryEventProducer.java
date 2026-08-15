package com.apolo.orderflow.inventory.event.producer;

import com.apolo.orderflow.inventory.entity.OutboxEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutionException;

@Component
public class InventoryEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;

    public InventoryEventProducer(
            KafkaTemplate<String, String> kafkaTemplate
    ) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publish(OutboxEvent event) {

        try {
            kafkaTemplate
                    .send(
                            event.getTopic(),
                            event.getAggregateId().toString(),
                            event.getPayload()
                    )
                    .get();

            event.markAsPublished();

        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(
                    "Kafka publishing was interrupted",
                    exception
            );

        } catch (ExecutionException exception) {
            throw new IllegalStateException(
                    "Could not publish outbox event",
                    exception
            );
        }
    }
}
