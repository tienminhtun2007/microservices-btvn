package org.example.orderservice.models.services;

import org.example.orderservice.models.dto.requests.OrderRequest;
import org.example.orderservice.models.dto.responses.OrderResponse;

public interface OrderService {

    OrderResponse findById(Long id);

    OrderResponse create(OrderRequest request);

}
