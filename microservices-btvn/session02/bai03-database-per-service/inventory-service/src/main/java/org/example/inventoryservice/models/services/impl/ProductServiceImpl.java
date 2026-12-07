package org.example.inventoryservice.models.services.impl;

import org.example.inventoryservice.exceptions.ResourceNotFoundException;
import org.example.inventoryservice.models.dto.requests.ProductRequest;
import org.example.inventoryservice.models.dto.responses.ProductResponse;
import org.example.inventoryservice.models.mappers.ProductMapper;
import org.example.inventoryservice.models.repositories.ProductRepository;
import org.example.inventoryservice.models.services.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    @Override
    public List<ProductResponse> findAll() {
        return productRepository.findAll().stream().map(productMapper::toResponse).toList();
    }

    @Override
    public ProductResponse findById(Long id) {
        return productRepository.findById(id)
                .map(productMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    @Override
    public ProductResponse create(ProductRequest request) {
        return productMapper.toResponse(productRepository.save(productMapper.toEntity(request)));
    }
}
