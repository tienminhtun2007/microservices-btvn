package org.example.doctorservice.controllers;

import org.example.doctorservice.models.dto.requests.DoctorRequestDTO;
import org.example.doctorservice.models.dto.responses.DoctorResponseDTO;
import org.example.doctorservice.models.services.DoctorService;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/doctors")
@RequiredArgsConstructor
public class DoctorController {
    private final DoctorService doctorService;

    @GetMapping
    public ResponseEntity<List<DoctorResponseDTO>> getAllDoctors() {
        return ResponseEntity.ok(doctorService.findAll());
    }

    @RateLimiter(name = "searchDoctorLimit")
    @GetMapping("/search")
    public ResponseEntity<List<DoctorResponseDTO>> searchDoctors(@RequestParam(defaultValue = "") String keyword) {
        return ResponseEntity.ok(doctorService.search(keyword));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DoctorResponseDTO> getDoctorById(@PathVariable Long id) {
        return ResponseEntity.ok(doctorService.findById(id));
    }

    @PostMapping
    public ResponseEntity<DoctorResponseDTO> createDoctor(@Valid @RequestBody DoctorRequestDTO request) {
        return ResponseEntity.status(201).body(doctorService.create(request));
    }

}
