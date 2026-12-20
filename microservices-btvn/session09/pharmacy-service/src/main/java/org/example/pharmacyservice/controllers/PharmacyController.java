package org.example.pharmacyservice.controllers;

import org.example.pharmacyservice.models.dto.requests.MedicineRequestDTO;
import org.example.pharmacyservice.models.dto.responses.BranchInfoDTO;
import org.example.pharmacyservice.models.dto.responses.MedicineResponseDTO;
import org.example.pharmacyservice.models.dto.responses.StockCheckResponseDTO;
import org.example.pharmacyservice.models.services.MedicineService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RefreshScope
@RestController
@RequestMapping("/api/v1/pharmacy")
public class PharmacyController {
    private final MedicineService medicineService;

    @Value("${app.branch-name}")
    private String branchName;

    @Value("${app.hotline}")
    private String hotline;

    public PharmacyController(MedicineService medicineService) {
        this.medicineService = medicineService;
    }

    @GetMapping("/info")
    public ResponseEntity<BranchInfoDTO> getBranchInfo() {
        return ResponseEntity.ok(new BranchInfoDTO(branchName, hotline));
    }

    @PostMapping("/medicines")
    public ResponseEntity<MedicineResponseDTO> createMedicine(@Valid @RequestBody MedicineRequestDTO request) {
        return ResponseEntity.status(201).body(medicineService.create(request));
    }

    @GetMapping("/medicines")
    public ResponseEntity<List<MedicineResponseDTO>> getAllMedicines() {
        return ResponseEntity.ok(medicineService.findAll());
    }

    @GetMapping("/medicines/{code}/stock")
    public ResponseEntity<StockCheckResponseDTO> checkStock(@PathVariable String code) {
        return ResponseEntity.ok(medicineService.checkStock(code));
    }

}
