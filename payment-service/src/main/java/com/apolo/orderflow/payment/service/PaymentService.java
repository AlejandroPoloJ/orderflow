package com.apolo.orderflow.payment.service;

import com.apolo.orderflow.payment.dto.response.PaymentResponse;
import com.apolo.orderflow.payment.entity.OrderPaymentContext;
import com.apolo.orderflow.payment.entity.OutboxEvent;
import com.apolo.orderflow.payment.entity.Payment;
import com.apolo.orderflow.payment.enums.PaymentStatus;
import com.apolo.orderflow.payment.event.mapper.PaymentEventMapper;
import com.apolo.orderflow.payment.event.model.StockReservedEvent;
import com.apolo.orderflow.payment.exception.OrderPaymentContextNotFoundException;
import com.apolo.orderflow.payment.repository.OrderPaymentContextRepository;
import com.apolo.orderflow.payment.repository.OutboxEventRepository;
import com.apolo.orderflow.payment.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class PaymentService {

    private static final String DEFAULT_PAYMENT_METHOD = "CREDIT_CARD";

    private final PaymentRepository paymentRepository;
    private final OrderPaymentContextRepository orderPaymentContextRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final PaymentEventMapper paymentEventMapper;

    public PaymentService(
            PaymentRepository paymentRepository,
            OrderPaymentContextRepository orderPaymentContextRepository,
            OutboxEventRepository outboxEventRepository,
            PaymentEventMapper paymentEventMapper
    ) {
        this.paymentRepository = paymentRepository;
        this.orderPaymentContextRepository = orderPaymentContextRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.paymentEventMapper = paymentEventMapper;
    }

    public List<PaymentResponse> getByOrderId(UUID orderId) {
        return paymentRepository.findByOrderId(orderId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void processPayment(StockReservedEvent event) {

        UUID orderId = event.correlationId();

        OrderPaymentContext context = orderPaymentContextRepository
                .findById(orderId)
                .orElseThrow(() -> new OrderPaymentContextNotFoundException(orderId));

        Payment payment = Payment.process(
                orderId,
                context.getTotalAmount(),
                DEFAULT_PAYMENT_METHOD
        );

        paymentRepository.save(payment);

        orderPaymentContextRepository.delete(context);

        String topic = payment.getStatus() == PaymentStatus.APPROVED
                ? "payment.approved"
                : "payment.rejected";

        OutboxEvent outboxEvent = new OutboxEvent(
                payment.getId(),
                topic,
                paymentEventMapper.toJson(payment)
        );

        outboxEventRepository.save(outboxEvent);
    }

    private PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getOrderId(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getStatus(),
                payment.getCreatedAt()
        );
    }
}