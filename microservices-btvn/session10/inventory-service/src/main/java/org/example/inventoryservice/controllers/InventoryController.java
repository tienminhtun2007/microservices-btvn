package org.example.inventoryservice.controllers;

import org.example.inventoryservice.models.dto.requests.MedicineRequestDTO;
import org.example.inventoryservice.models.entities.Medicine;
import org.example.inventoryservice.models.entities.StockOrder;
import org.example.inventoryservice.models.services.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
public class InventoryController {
    private final InventoryService inventoryService;

    @PostMapping("/medicines")
    public ResponseEntity<Medicine> createMedicine(@Valid @RequestBody MedicineRequestDTO request) {
        return ResponseEntity.status(201).body(inventoryService.createMedicine(request));
    }

    @GetMapping("/medicines")
    public ResponseEntity<List<Medicine>> getAllMedicines() {
        return ResponseEntity.ok(inventoryService.findAllMedicines());
    }

    @GetMapping("/medicines/{id}")
    public ResponseEntity<Medicine> getMedicineById(@PathVariable Long id) {
        return ResponseEntity.ok(inventoryService.findMedicineById(id));
    }

    @GetMapping("/orders")
    public ResponseEntity<List<StockOrder>> getAllOrders() {
        return ResponseEntity.ok(inventoryService.findAllOrders());
    }

}
