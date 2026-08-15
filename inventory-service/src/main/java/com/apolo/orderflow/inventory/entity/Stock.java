package com.apolo.orderflow.inventory.entity;

import jakarta.persistence.*;
import lombok.Getter;

import java.util.UUID;

@Entity
@Table(name = "stocks")
@Getter
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String productId;

    @Column(nullable = false)
    private String productName;

    @Column(nullable = false)
    private Integer availableQuantity;

    @Column(nullable = false)
    private Integer reservedQuantity;

    @Version
    private Long version;

    protected Stock() {
    }

    public Stock(
            String productId,
            String productName,
            Integer availableQuantity
    ) {
        this.productId = productId;
        this.productName = productName;
        this.availableQuantity = availableQuantity;
        this.reservedQuantity = 0;
    }

    public void reserve(int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        if (availableQuantity < quantity) {
            throw new IllegalStateException(
                    "Insufficient stock for product: " + productId
            );
        }

        availableQuantity -= quantity;
        reservedQuantity += quantity;
    }

    public void release(int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        if (reservedQuantity < quantity) {
            throw new IllegalStateException(
                    "Insufficient reserved stock for product: " + productId
            );
        }

        reservedQuantity -= quantity;
        availableQuantity += quantity;
    }

    public void confirm(int quantity) {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero"
            );
        }

        if (reservedQuantity < quantity) {
            throw new IllegalStateException(
                    "Insufficient reserved stock for product: " + productId
            );
        }

        reservedQuantity -= quantity;
    }
}