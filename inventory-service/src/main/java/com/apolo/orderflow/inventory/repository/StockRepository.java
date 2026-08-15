package com.apolo.orderflow.inventory.repository;

import com.apolo.orderflow.inventory.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StockRepository
        extends JpaRepository<Stock, UUID> {

    Optional<Stock> findByProductId(String productId);
    List<Stock> findByProductIdIn(List<String> productIds);
}