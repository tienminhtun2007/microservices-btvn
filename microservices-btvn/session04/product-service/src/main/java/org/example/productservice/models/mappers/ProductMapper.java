package org.example.productservice.models.mappers;

import org.example.productservice.models.dto.requests.ProductRequestDTO;
import org.example.productservice.models.dto.responses.ProductResponseDTO;
import org.example.productservice.models.entities.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(target = "id", ignore = true)
    Product toEntity(ProductRequestDTO req);

    ProductResponseDTO toResponse(Product product);

}
