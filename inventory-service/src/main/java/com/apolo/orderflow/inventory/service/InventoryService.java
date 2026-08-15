package com.apolo.orderflow.inventory.service;

import com.apolo.orderflow.inventory.dto.response.StockResponse;
import com.apolo.orderflow.inventory.entity.OutboxEvent;
import com.apolo.orderflow.inventory.entity.Stock;
import com.apolo.orderflow.inventory.event.model.*;
import com.apolo.orderflow.inventory.exception.StockNotFoundException;
import com.apolo.orderflow.inventory.repository.OutboxEventRepository;
import com.apolo.orderflow.inventory.repository.StockRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class InventoryService {

    private final StockRepository stockRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public InventoryService(
            StockRepository stockRepository,
            OutboxEventRepository outboxEventRepository,
            ObjectMapper objectMapper
    ) {
        this.stockRepository = stockRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
    }

    public StockResponse getStock(String productId) {

        Stock stock = stockRepository.findByProductId(productId)
                .orElseThrow(() ->
                        new StockNotFoundException(productId)
                );

        return toResponse(stock);
    }

    public List<StockResponse> getStock(List<String> productIds) {

        return stockRepository.findByProductIdIn(productIds)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void reserveStock(OrderCreatedEvent event) {

        List<String> productIds = event.payload()
                .items()
                .stream()
                .map(OrderCreatedItem::productId)
                .toList();

        List<Stock> stocks =
                stockRepository.findByProductIdIn(productIds);

        if (stocks.size() != productIds.size()) {
            saveRejectedEvent(
                    event,
                    "One or more products do not exist in inventory"
            );
            return;
        }

        Map<String, Stock> stockByProduct = stocks.stream()
                .collect(Collectors.toMap(
                        Stock::getProductId,
                        Function.identity()
                ));

        for (OrderCreatedItem item : event.payload().items()) {

            Stock stock = stockByProduct.get(item.productId());

            if (stock.getAvailableQuantity() < item.quantity()) {
                saveRejectedEvent(
                        event,
                        "Insufficient stock for product: "
                                + item.productId()
                );
                return;
            }
        }

        for (OrderCreatedItem item : event.payload().items()) {
            stockByProduct
                    .get(item.productId())
                    .reserve(item.quantity());
        }

        saveReservedEvent(event);
    }

    private void saveReservedEvent(OrderCreatedEvent event) {

        List<ReservedItem> items = event.payload()
                .items()
                .stream()
                .map(item -> new ReservedItem(
                        item.productId(),
                        item.quantity()
                ))
                .toList();

        StockReservedEvent reservedEvent =
                new StockReservedEvent(
                        UUID.randomUUID(),
                        "StockReserved",
                        event.correlationId(),
                        Instant.now(),
                        new StockReservedPayload(items)
                );

        saveOutboxEvent(
                reservedEvent.eventId(),
                reservedEvent.eventType(),
                reservedEvent.correlationId(),
                "stock.reserved",
                reservedEvent
        );
    }

    private void saveRejectedEvent(
            OrderCreatedEvent event,
            String reason
    ) {

        StockRejectedEvent rejectedEvent =
                new StockRejectedEvent(
                        UUID.randomUUID(),
                        "StockRejected",
                        event.correlationId(),
                        Instant.now(),
                        new StockRejectedPayload(reason)
                );

        saveOutboxEvent(
                rejectedEvent.eventId(),
                rejectedEvent.eventType(),
                rejectedEvent.correlationId(),
                "stock.rejected",
                rejectedEvent
        );
    }

    private void saveOutboxEvent(
            UUID eventId,
            String eventType,
            UUID aggregateId,
            String topic,
            Object event
    ) {
        try {
            String payload = objectMapper.writeValueAsString(event);

            OutboxEvent outboxEvent = new OutboxEvent(
                    eventId,
                    eventType,
                    aggregateId,
                    topic,
                    payload,
                    Instant.now()
            );

            outboxEventRepository.save(outboxEvent);

        } catch (JsonProcessingException exception) {
            throw new IllegalStateException(
                    "Could not serialize outbox event",
                    exception
            );
        }
    }

    private StockResponse toResponse(Stock stock) {
        return new StockResponse(
                stock.getId(),
                stock.getProductId(),
                stock.getProductName(),
                stock.getAvailableQuantity(),
                stock.getReservedQuantity()
        );
    }
}