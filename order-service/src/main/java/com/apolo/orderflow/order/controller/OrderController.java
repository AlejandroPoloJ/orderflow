package com.apolo.orderflow.order.controller;

import com.apolo.orderflow.order.dto.request.CreateOrderRequest;
import com.apolo.orderflow.order.dto.response.OrderResponse;
import com.apolo.orderflow.order.enums.OrderStatus;
import com.apolo.orderflow.order.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request
    ) {
        OrderResponse response = orderService.createOrder(request);

        return ResponseEntity
                .created(URI.create("/api/orders/" + response.id()))
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrder(
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(
                orderService.getOrder(id)
        );
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> listOrders(
            @RequestParam(required = false) String customerId,
            @RequestParam(required = false) OrderStatus status
    ) {
        return ResponseEntity.ok(
                orderService.listOrders(customerId, status)
        );
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<OrderResponse> cancelOrder(
            @PathVariable UUID id
    ) {
        return ResponseEntity.ok(
                orderService.cancelOrder(id)
        );
    }
}