package com.apolo.orderflow.inventory.controller;

import com.apolo.orderflow.inventory.dto.response.StockResponse;
import com.apolo.orderflow.inventory.service.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping("/{productId}")
    public ResponseEntity<StockResponse> getStock(
            @PathVariable String productId
    ) {
        return ResponseEntity.ok(
                inventoryService.getStock(productId)
        );
    }

    @GetMapping
    public ResponseEntity<List<StockResponse>> getStock(
            @RequestParam List<String> productIds
    ) {
        return ResponseEntity.ok(
                inventoryService.getStock(productIds)
        );
    }
}