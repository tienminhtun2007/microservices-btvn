package org.example.pharmacyservice.controllers;

import org.example.pharmacyservice.models.dto.requests.BillItemDTO;
import org.example.pharmacyservice.models.dto.requests.BillRequestDTO;
import org.example.pharmacyservice.models.dto.responses.BillResponseDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;

@RefreshScope
@RestController
@RequestMapping("/api/v1/bill")
public class BillController {

    @Value("${pharmacy.vat-rate}")
    private BigDecimal vatRate;

    @Value("${app.branch-name}")
    private String branchName;

    @PostMapping
    public ResponseEntity<BillResponseDTO> calculateBill(@Valid @RequestBody BillRequestDTO request) {
        BigDecimal subtotal = request.items().stream()
                .map(this::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal vatAmount = subtotal.multiply(vatRate)
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
        BigDecimal total = subtotal.add(vatAmount);
        return ResponseEntity.ok(new BillResponseDTO(branchName, request.items(), subtotal, vatRate, vatAmount, total));
    }

    private BigDecimal lineTotal(BillItemDTO item) {
        return item.price().multiply(BigDecimal.valueOf(item.quantity()));
    }
}
