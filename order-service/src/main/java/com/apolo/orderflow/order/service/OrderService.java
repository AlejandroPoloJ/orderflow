package com.apolo.orderflow.order.service;

import com.apolo.orderflow.order.dto.request.CreateOrderRequest;
import com.apolo.orderflow.order.dto.request.OrderItemRequest;
import com.apolo.orderflow.order.dto.response.OrderItemResponse;
import com.apolo.orderflow.order.dto.response.OrderResponse;
import com.apolo.orderflow.order.entity.Order;
import com.apolo.orderflow.order.entity.OrderItem;
import com.apolo.orderflow.order.entity.OutboxEvent;
import com.apolo.orderflow.order.enums.OrderStatus;
import com.apolo.orderflow.order.event.model.OrderCreatedEvent;
import com.apolo.orderflow.order.event.model.OrderCreatedItem;
import com.apolo.orderflow.order.event.model.OrderCreatedPayload;
import com.apolo.orderflow.order.exception.OrderNotFoundException;
import com.apolo.orderflow.order.repository.OrderRepository;
import com.apolo.orderflow.order.repository.OutboxEventRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public OrderService(OrderRepository orderRepository, OutboxEventRepository outboxEventRepository, ObjectMapper objectMapper) {
        this.orderRepository = orderRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {

        List<OrderItem> items = request.items()
                .stream()
                .map(this::toEntity)
                .toList();

        Order order = new Order(
                request.customerId(),
                items
        );

        Order savedOrder = orderRepository.save(order);

        OrderCreatedEvent event = buildOrderCreatedEvent(savedOrder);

        try {
            String payload = objectMapper.writeValueAsString(event);

            OutboxEvent outboxEvent = new OutboxEvent(
                    event.eventId(),
                    event.eventType(),
                    event.correlationId(),
                    "order.created",
                    payload,
                    event.occurredAt()
            );

            outboxEventRepository.save(outboxEvent);

        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(
                    "Could not serialize OrderCreated event",
                    exception
            );
        }

        return toResponse(savedOrder);
    }

    @Transactional
    public void reserveStock(UUID orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        order.reserveStock();
    }

    private OrderCreatedEvent buildOrderCreatedEvent(Order order) {

        return new OrderCreatedEvent(
                UUID.randomUUID(),
                "OrderCreated",
                order.getId(),
                Instant.now(),
                new OrderCreatedPayload(
                        order.getId(),
                        order.getCustomerId(),
                        order.getItems()
                                .stream()
                                .map(item -> new OrderCreatedItem(
                                        item.getProductId(),
                                        item.getQuantity(),
                                        item.getUnitPrice()
                                ))
                                .toList(),
                        order.getTotalAmount()
                )
        );
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrder(UUID id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> listOrders(
            String customerId,
            OrderStatus status
    ) {
        List<Order> orders;

        if (customerId != null && status != null) {
            orders = orderRepository
                    .findByCustomerIdAndStatus(customerId, status);
        } else if (customerId != null) {
            orders = orderRepository.findByCustomerId(customerId);
        } else if (status != null) {
            orders = orderRepository.findByStatus(status);
        } else {
            orders = orderRepository.findAll();
        }

        return orders.stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public OrderResponse cancelOrder(UUID id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException(id));

        order.cancel();

        return toResponse(order);
    }

    private OrderItem toEntity(OrderItemRequest request) {
        return new OrderItem(
                request.productId(),
                request.quantity(),
                request.unitPrice()
        );
    }

    private OrderResponse toResponse(Order order) {

        List<OrderItemResponse> items = order.getItems()
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getId(),
                        item.getProductId(),
                        item.getQuantity(),
                        item.getUnitPrice()
                ))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getCustomerId(),
                items,
                order.getTotalAmount(),
                order.getStatus(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}