package org.example.medicineservice.controllers;

import org.example.medicineservice.models.dto.requests.ImportRequestDTO;
import org.example.medicineservice.models.dto.requests.MedicineRequestDTO;
import org.example.medicineservice.models.dto.responses.SaleResultDTO;
import org.example.medicineservice.models.entities.Medicine;
import org.example.medicineservice.models.services.MedicineService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/v1/medicines")
@RequiredArgsConstructor
public class MedicineController {
    private final MedicineService medicineService;

    @GetMapping
    public ResponseEntity<List<Medicine>> findAll() {
        return ResponseEntity.ok(medicineService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Medicine> findById(@PathVariable Long id) {
        return ResponseEntity.ok(medicineService.findById(id));
    }

    @PostMapping
    public ResponseEntity<Medicine> create(@Valid @RequestBody MedicineRequestDTO request) {
        return ResponseEntity.status(201).body(medicineService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Medicine> update(@PathVariable Long id, @Valid @RequestBody MedicineRequestDTO request) {
        Medicine medicine = Medicine.builder()
                .id(id)
                .name(request.name())
                .manufacturer(request.manufacturer())
                .price(request.price())
                .stock(request.stock())
                .build();
        return ResponseEntity.ok(medicineService.updateMedicine(medicine));
    }

    @PostMapping("/imports")
    public ResponseEntity<Medicine> importStock(@Valid @RequestBody ImportRequestDTO request) {
        return ResponseEntity.ok(medicineService.importStock(request));
    }

    @PostMapping("/{id}/sell")
    public ResponseEntity<SaleResultDTO> sell(@PathVariable Long id, @RequestParam(defaultValue = "Nhân viên") String staff) {
        SaleResultDTO result = medicineService.sellMedicine(id, staff);
        return ResponseEntity.status(result.success() ? 200 : 409).body(result);
    }

    @PostMapping("/{id}/sell/race")
    public ResponseEntity<List<SaleResultDTO>> sellRace(@PathVariable Long id) {
        CompletableFuture<SaleResultDTO> staffA = CompletableFuture.supplyAsync(() -> medicineService.sellMedicine(id, "Nhân viên A"));
        CompletableFuture<SaleResultDTO> staffB = CompletableFuture.supplyAsync(() -> medicineService.sellMedicine(id, "Nhân viên B"));
        return ResponseEntity.ok(List.of(staffA.join(), staffB.join()));
    }

}
