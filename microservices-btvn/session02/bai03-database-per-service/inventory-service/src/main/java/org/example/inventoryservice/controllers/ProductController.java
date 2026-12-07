package org.example.inventoryservice.controllers;

import org.example.inventoryservice.models.dto.requests.ProductRequest;
import org.example.inventoryservice.models.dto.responses.ProductResponse;
import org.example.inventoryservice.models.dto.wrappers.ApiResponse;
import org.example.inventoryservice.models.services.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProductResponse>>> getAllProducts() {
        return ResponseEntity.ok(new ApiResponse<>(productService.findAll(), 200, "Products retrieved successfully"));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProductResponse>> getProductById(@PathVariable Long id) {
        return ResponseEntity.ok(new ApiResponse<>(productService.findById(id), 200, "Product retrieved successfully"));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ProductResponse>> createProduct(@Valid @RequestBody ProductRequest request) {
        return ResponseEntity.status(201).body(new ApiResponse<>(productService.create(request), 201, "Product created successfully"));
    }

}
