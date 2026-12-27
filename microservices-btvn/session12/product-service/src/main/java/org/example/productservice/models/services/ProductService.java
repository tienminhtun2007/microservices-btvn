package org.example.productservice.models.services;

import org.example.productservice.models.dto.requests.ProductRequestDTO;
import org.example.productservice.models.dto.responses.PurchaseResultDTO;
import org.example.productservice.models.entities.Product;

import java.util.List;

public interface ProductService {

    List<Product> findAll();

    Product findById(Long id);

    Product create(ProductRequestDTO request);

    Product updateProduct(Long id, ProductRequestDTO request);

    PurchaseResultDTO purchase(Long id, String customer);

}
