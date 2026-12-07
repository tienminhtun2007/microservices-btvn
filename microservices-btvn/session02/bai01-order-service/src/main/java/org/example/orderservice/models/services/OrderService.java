package org.example.orderservice.models.services;

import org.example.orderservice.models.dto.requests.OrderRequest;
import org.example.orderservice.models.dto.responses.OrderResponse;

import java.util.List;

public interface OrderService {

    String healthCheck();

    List<OrderResponse> findAll();

    OrderResponse findById(Long id);

    OrderResponse create(OrderRequest request);

}
