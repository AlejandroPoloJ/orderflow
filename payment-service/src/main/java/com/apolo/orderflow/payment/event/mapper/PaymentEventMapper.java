package com.apolo.orderflow.payment.event.mapper;

import com.apolo.orderflow.payment.entity.Payment;
import com.apolo.orderflow.payment.enums.PaymentStatus;
import com.apolo.orderflow.payment.event.model.PaymentApprovedEvent;
import com.apolo.orderflow.payment.event.model.PaymentApprovedPayload;
import com.apolo.orderflow.payment.event.model.PaymentRejectedEvent;
import com.apolo.orderflow.payment.event.model.PaymentRejectedPayload;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class PaymentEventMapper {

    private final ObjectMapper objectMapper;

    public PaymentEventMapper(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String toJson(Payment payment) {
        try {
            Object event = payment.getStatus() == PaymentStatus.APPROVED
                    ? toApprovedEvent(payment)
                    : toRejectedEvent(payment);

            return objectMapper.writeValueAsString(event);

        } catch (Exception exception) {
            throw new IllegalStateException("Could not serialize payment event", exception);
        }
    }

    private PaymentApprovedEvent toApprovedEvent(Payment payment) {
        return new PaymentApprovedEvent(
                UUID.randomUUID(),
                "PaymentApproved",
                payment.getOrderId(),
                Instant.now(),
                new PaymentApprovedPayload(
                        payment.getId(),
                        payment.getOrderId(),
                        payment.getAmount()
                )
        );
    }

    private PaymentRejectedEvent toRejectedEvent(Payment payment) {
        return new PaymentRejectedEvent(
                UUID.randomUUID(),
                "PaymentRejected",
                payment.getOrderId(),
                Instant.now(),
                new PaymentRejectedPayload(
                        payment.getId(),
                        payment.getOrderId(),
                        payment.getAmount()
                )
        );
    }
}