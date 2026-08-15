package com.apolo.orderflow.order.entity;

import com.apolo.orderflow.order.enums.OrderStatus;
import com.apolo.orderflow.order.exception.InvalidOrderStateException;
import jakarta.persistence.*;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "orders")
@Getter
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String customerId;

    @OneToMany(
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @JoinColumn(name = "order_id", nullable = false)
    private List<OrderItem> items = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal totalAmount;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    protected Order() {
    }

    public Order(
            String customerId,
            List<OrderItem> items
    ) {
        this.customerId = customerId;
        this.items.addAll(items);
        this.totalAmount = calculateTotal();
        this.status = OrderStatus.CREATED;
        this.createdAt = LocalDateTime.now(ZoneId.systemDefault());
        this.updatedAt = this.createdAt;
    }

    private BigDecimal calculateTotal() {
        return items.stream()
                .map(OrderItem::calculateSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void reserveStock() {
        transitionTo(OrderStatus.PENDING_PAYMENT);
    }

    public void approvePayment() {
        transitionTo(OrderStatus.CONFIRMED);
    }

    public void rejectPayment() {
        transitionTo(OrderStatus.CANCELLED);
    }

    public void rejectStock() {
        transitionTo(OrderStatus.CANCELLED);
    }

    public void cancel() {
        transitionTo(OrderStatus.CANCELLED);
    }

    private void transitionTo(OrderStatus newStatus) {

        boolean validTransition = switch (status) {
            case CREATED ->
                    newStatus == OrderStatus.PENDING_PAYMENT
                            || newStatus == OrderStatus.CANCELLED;

            case PENDING_PAYMENT ->
                    newStatus == OrderStatus.CONFIRMED
                            || newStatus == OrderStatus.CANCELLED;

            case CONFIRMED, CANCELLED -> false;
        };

        if (!validTransition) {
            throw new InvalidOrderStateException(
                    "Invalid order status transition from "
                            + status
                            + " to "
                            + newStatus
            );
        }

        this.status = newStatus;
        this.updatedAt = LocalDateTime.now(ZoneId.systemDefault());
    }

}