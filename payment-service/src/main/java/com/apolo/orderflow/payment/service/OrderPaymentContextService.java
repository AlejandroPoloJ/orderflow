package com.apolo.orderflow.payment.service;

import com.apolo.orderflow.payment.entity.OrderPaymentContext;
import com.apolo.orderflow.payment.event.model.OrderCreatedPayload;
import com.apolo.orderflow.payment.repository.OrderPaymentContextRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderPaymentContextService {

    private final OrderPaymentContextRepository repository;

    @Transactional
    public void save(OrderCreatedPayload payload) {
        repository.save(new OrderPaymentContext(
                payload.orderId(),
                payload.customerId(),
                payload.totalAmount()
        ));
    }
}
