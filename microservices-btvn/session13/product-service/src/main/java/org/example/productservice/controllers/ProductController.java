package org.example.productservice.controllers;

import org.example.productservice.models.dto.responses.ProductResponseDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @GetMapping
    public ResponseEntity<List<ProductResponseDTO>> findAll() {
        return ResponseEntity.ok(List.of(
                new ProductResponseDTO(1L, "Bàn phím cơ", new BigDecimal("1200000")),
                new ProductResponseDTO(2L, "Chuột không dây", new BigDecimal("450000")),
                new ProductResponseDTO(3L, "Tai nghe Bluetooth", new BigDecimal("890000"))
        ));
    }

}
