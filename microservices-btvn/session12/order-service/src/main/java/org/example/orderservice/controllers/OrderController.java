package org.example.orderservice.controllers;

import org.example.orderservice.models.dto.requests.OrderRequestDTO;
import org.example.orderservice.models.dto.responses.OrderResponseDTO;
import org.example.orderservice.models.entities.Order;
import org.example.orderservice.models.services.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponseDTO> placeOrder(@Valid @RequestBody OrderRequestDTO request) {
        return ResponseEntity.status(201).body(orderService.placeOrder(request));
    }

    @GetMapping
    public ResponseEntity<List<Order>> findAll() {
        return ResponseEntity.ok(orderService.findAll());
    }

}
