package org.example.customerservice.models.services;

import org.example.customerservice.models.dto.requests.CustomerRequestDTO;
import org.example.customerservice.models.dto.requests.LoginRequestDTO;
import org.example.customerservice.models.dto.responses.CustomerResponseDTO;

import java.util.List;

public interface CustomerService {

    CustomerResponseDTO register(CustomerRequestDTO request);

    CustomerResponseDTO findById(Long id);

    List<CustomerResponseDTO> findAll();

    CustomerResponseDTO update(Long id, CustomerRequestDTO request);

    void delete(Long id);

    CustomerResponseDTO login(LoginRequestDTO request);

}
