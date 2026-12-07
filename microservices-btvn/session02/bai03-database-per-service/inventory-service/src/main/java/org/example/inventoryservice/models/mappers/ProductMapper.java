package org.example.inventoryservice.models.mappers;

import org.example.inventoryservice.models.dto.requests.ProductRequest;
import org.example.inventoryservice.models.dto.responses.ProductResponse;
import org.example.inventoryservice.models.entities.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(target = "id", ignore = true)
    Product toEntity(ProductRequest req);

    ProductResponse toResponse(Product product);

}
