package org.example.productservice.controllers;

import org.example.productservice.models.dto.requests.ProductRequestDTO;
import org.example.productservice.models.dto.responses.FlashSaleReportDTO;
import org.example.productservice.models.dto.responses.PurchaseResultDTO;
import org.example.productservice.models.entities.Product;
import org.example.productservice.models.services.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @GetMapping
    public ResponseEntity<List<Product>> findAll() {
        return ResponseEntity.ok(productService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> findById(@PathVariable Long id) {
        return ResponseEntity.ok(productService.findById(id));
    }

    @PostMapping
    public ResponseEntity<Product> create(@Valid @RequestBody ProductRequestDTO request) {
        return ResponseEntity.status(201).body(productService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Product> update(@PathVariable Long id, @Valid @RequestBody ProductRequestDTO request) {
        return ResponseEntity.ok(productService.updateProduct(id, request));
    }

    @PostMapping("/{id}/purchase")
    public ResponseEntity<PurchaseResultDTO> purchase(@PathVariable Long id, @RequestParam(defaultValue = "Khách hàng") String customer) {
        PurchaseResultDTO result = productService.purchase(id, customer);
        return ResponseEntity.status(result.success() ? 200 : 409).body(result);
    }

    @PostMapping("/{id}/flash-sale")
    public ResponseEntity<FlashSaleReportDTO> flashSale(@PathVariable Long id, @RequestParam(defaultValue = "100") int buyers) {
        List<PurchaseResultDTO> results;
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<Future<PurchaseResultDTO>> futures = IntStream.rangeClosed(1, buyers)
                    .mapToObj(i -> executor.submit(() -> productService.purchase(id, "Khách " + i)))
                    .toList();
            results = futures.stream().map(future -> {
                try {
                    return future.get();
                } catch (Exception ex) {
                    return new PurchaseResultDTO("unknown", false, ex.getMessage());
                }
            }).toList();
        }
        long success = results.stream().filter(PurchaseResultDTO::success).count();
        return ResponseEntity.ok(new FlashSaleReportDTO(
                buyers,
                success,
                buyers - success,
                productService.findById(id).getStock()
        ));
    }

}
