package org.example.productservice.models.services.impl;

import org.example.productservice.exceptions.ResourceNotFoundException;
import org.example.productservice.models.dto.requests.ProductRequestDTO;
import org.example.productservice.models.dto.responses.ProductResponseDTO;
import org.example.productservice.models.mappers.ProductMapper;
import org.example.productservice.models.repositories.ProductRepository;
import org.example.productservice.models.services.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    @Override
    public ProductResponseDTO create(ProductRequestDTO request) {
        return productMapper.toResponse(productRepository.save(productMapper.toEntity(request)));
    }

    @Override
    public ProductResponseDTO findById(Long id) {
        return productRepository.findById(id)
                .map(productMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Product với ID " + id + " không tồn tại trên hệ thống!"));
    }

    @Override
    public List<ProductResponseDTO> findAll() {
        return productRepository.findAll().stream().map(productMapper::toResponse).toList();
    }
}
