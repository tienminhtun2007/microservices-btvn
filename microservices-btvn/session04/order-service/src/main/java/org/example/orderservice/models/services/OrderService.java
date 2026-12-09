package org.example.orderservice.models.services;

import org.example.orderservice.models.dto.requests.OrderRequestDTO;
import org.example.orderservice.models.dto.responses.OrderResponseDTO;

public interface OrderService {

    OrderResponseDTO create(OrderRequestDTO request);

    OrderResponseDTO findById(Long id);

}
