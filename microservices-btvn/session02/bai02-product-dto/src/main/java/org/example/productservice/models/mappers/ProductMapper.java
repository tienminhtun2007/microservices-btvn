package org.example.productservice.models.mappers;

import org.example.productservice.models.dto.requests.ProductRequestDTO;
import org.example.productservice.models.dto.responses.ProductResponseDTO;
import org.example.productservice.models.entities.ProductEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    ProductEntity toEntity(ProductRequestDTO req);

    @Mapping(source = "id", target = "id")
    @Mapping(source = "name", target = "name")
    @Mapping(source = "sellPrice", target = "sellPrice")
    ProductResponseDTO toResponse(ProductEntity entity);

}
