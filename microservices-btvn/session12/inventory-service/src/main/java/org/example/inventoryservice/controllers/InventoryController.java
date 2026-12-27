package org.example.inventoryservice.controllers;

import org.example.inventoryservice.models.entities.Inventory;
import org.example.inventoryservice.models.entities.ProcessedOrder;
import org.example.inventoryservice.models.services.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inventories")
@RequiredArgsConstructor
public class InventoryController {
    private final InventoryService inventoryService;

    @GetMapping
    public ResponseEntity<List<Inventory>> findAll() {
        return ResponseEntity.ok(inventoryService.findAllInventories());
    }

    @GetMapping("/processed-orders")
    public ResponseEntity<List<ProcessedOrder>> findProcessedOrders() {
        return ResponseEntity.ok(inventoryService.findAllProcessedOrders());
    }

}
