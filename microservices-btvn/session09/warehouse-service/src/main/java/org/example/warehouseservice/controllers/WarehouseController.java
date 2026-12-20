package org.example.warehouseservice.controllers;

import org.example.warehouseservice.models.dto.responses.StockResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/warehouse")
public class WarehouseController {
    private static final Map<String, Integer> STOCKS = Map.of(
            "PARA500", 1200,
            "AMOX250", 540,
            "VITC1000", 860
    );

    @GetMapping("/stock/{medicineCode}")
    public ResponseEntity<StockResponseDTO> getStock(@PathVariable String medicineCode) {
        log.info("Kho tổng nhận yêu cầu kiểm tra tồn kho: {}", medicineCode);
        Integer quantity = STOCKS.getOrDefault(medicineCode.toUpperCase(), 0);
        return ResponseEntity.ok(new StockResponseDTO(medicineCode.toUpperCase(), quantity, "WAREHOUSE"));
    }

}
