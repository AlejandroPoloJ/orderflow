package com.apolo.orderflow.payment.event.producer;

import com.apolo.orderflow.payment.entity.OutboxEvent;
import com.apolo.orderflow.payment.repository.OutboxEventRepository;
import jakarta.transaction.Transactional;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OutboxPublisher {

    private final OutboxEventRepository outboxEventRepository;
    private final PaymentEventProducer paymentEventProducer;

    public OutboxPublisher(
            OutboxEventRepository outboxEventRepository,
            PaymentEventProducer paymentEventProducer
    ) {
        this.outboxEventRepository = outboxEventRepository;
        this.paymentEventProducer = paymentEventProducer;
    }

    @Scheduled(fixedDelay = 5000)
    @Transactional
    public void publishPendingEvents() {

        List<OutboxEvent> events =
                outboxEventRepository.findTop100ByPublishedFalseOrderByOccurredAtAsc();

        for (OutboxEvent event : events) {
            paymentEventProducer.publish(event);
        }
    }
}
