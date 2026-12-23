package org.example.pharmacyservice.controllers;

import org.example.pharmacyservice.models.dto.requests.CheckoutRequestDTO;
import org.example.pharmacyservice.models.dto.responses.CheckoutResponseDTO;
import org.example.pharmacyservice.models.services.CheckoutService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class CheckoutController {
    private final CheckoutService checkoutService;

    @PostMapping("/checkout")
    public ResponseEntity<CheckoutResponseDTO> checkout(@Valid @RequestBody CheckoutRequestDTO request) {
        return ResponseEntity.ok(checkoutService.checkout(request));
    }

}
