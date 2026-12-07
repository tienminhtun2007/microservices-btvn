package org.example.orderservice.models.services.impl;

import org.example.orderservice.clients.ProductClient;
import org.example.orderservice.exceptions.BadRequestException;
import org.example.orderservice.exceptions.ResourceNotFoundException;
import org.example.orderservice.models.constants.OrderStatus;
import org.example.orderservice.models.dto.requests.OrderRequestDTO;
import org.example.orderservice.models.dto.responses.OrderResponseDTO;
import org.example.orderservice.models.dto.responses.ProductResponseDTO;
import org.example.orderservice.models.entities.Order;
import org.example.orderservice.models.repositories.OrderRepository;
import org.example.orderservice.models.services.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final ProductClient productClient;

    @Override
    public OrderResponseDTO create(OrderRequestDTO request) {
        ProductResponseDTO product = productClient.getProductById(request.productId());
        boolean fallback = productClient.isFallback(product);
        if (!fallback && product.stockQuantity() < request.quantity()) {
            throw new BadRequestException("Sản phẩm " + product.name() + " chỉ còn " + product.stockQuantity() + " trong kho");
        }
        Order order = Order.builder()
                .customerId(request.customerId())
                .productId(request.productId())
                .quantity(request.quantity())
                .orderDate(LocalDateTime.now())
                .totalAmount(product.price() * request.quantity())
                .status(fallback ? OrderStatus.PENDING_PRICE_CONFIRMATION : OrderStatus.PENDING)
                .build();
        order = orderRepository.save(order);
        return toResponse(order, product.name(), product.price());
    }

    @Override
    public OrderResponseDTO findById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order với ID " + id + " không tồn tại trên hệ thống!"));
        return toResponse(order, null, order.getTotalAmount() / order.getQuantity());
    }

    private OrderResponseDTO toResponse(Order order, String productName, Double unitPrice) {
        return new OrderResponseDTO(
                order.getId(),
                order.getCustomerId(),
                order.getProductId(),
                productName,
                unitPrice,
                order.getQuantity(),
                order.getTotalAmount(),
                order.getOrderDate(),
                order.getStatus()
        );
    }
}
