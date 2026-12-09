package org.example.orderservice.controllers;

import org.example.orderservice.clients.ProductDiscoveryClient;
import org.example.orderservice.models.dto.requests.OrderRequestDTO;
import org.example.orderservice.models.dto.responses.OrderResponseDTO;
import org.example.orderservice.models.dto.responses.ProductResponseDTO;
import org.example.orderservice.models.services.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;
    private final ProductDiscoveryClient productDiscoveryClient;

    @PostMapping
    public ResponseEntity<OrderResponseDTO> createOrder(@Valid @RequestBody OrderRequestDTO request) {
        return ResponseEntity.status(201).body(orderService.create(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDTO> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.findById(id));
    }

    @GetMapping("/discovery/products/{id}")
    public ResponseEntity<ProductResponseDTO> getProductViaDiscovery(@PathVariable Long id) {
        return ResponseEntity.ok(productDiscoveryClient.getProductById(id));
    }

}
