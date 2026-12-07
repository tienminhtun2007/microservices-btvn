package org.example.inventoryservice.models.services;

import org.example.inventoryservice.models.dto.requests.ProductRequest;
import org.example.inventoryservice.models.dto.responses.ProductResponse;

import java.util.List;

public interface ProductService {

    List<ProductResponse> findAll();

    ProductResponse findById(Long id);

    ProductResponse create(ProductRequest request);

}
