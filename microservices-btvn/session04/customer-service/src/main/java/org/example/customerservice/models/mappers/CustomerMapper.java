package org.example.customerservice.models.mappers;

import org.example.customerservice.models.dto.requests.CustomerRequestDTO;
import org.example.customerservice.models.dto.responses.CustomerResponseDTO;
import org.example.customerservice.models.entities.Customer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CustomerMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    Customer toEntity(CustomerRequestDTO req);

    CustomerResponseDTO toResponse(Customer customer);

}
