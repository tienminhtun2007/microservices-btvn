package org.example.orderservice.models.services.impl;

import org.example.orderservice.models.constants.OrderStatus;
import org.example.orderservice.models.dto.requests.OrderRequestDTO;
import org.example.orderservice.models.dto.responses.OrderResponseDTO;
import org.example.orderservice.models.entities.Order;
import org.example.orderservice.models.events.OrderCreatedEvent;
import org.example.orderservice.models.repositories.OrderRepository;
import org.example.orderservice.models.services.OrderService;
import org.example.orderservice.producers.OrderEventProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final OrderRepository orderRepository;
    private final OrderEventProducer orderEventProducer;

    @Override
    public OrderResponseDTO placeOrder(OrderRequestDTO request) {
        long start = System.currentTimeMillis();
        Order order = orderRepository.save(Order.builder()
                .productId(request.productId())
                .quantity(request.quantity())
                .customerEmail(request.customerEmail())
                .status(OrderStatus.CREATED)
                .createdAt(LocalDateTime.now())
                .build());
        orderEventProducer.send(new OrderCreatedEvent(
                order.getId(),
                order.getProductId(),
                order.getQuantity(),
                order.getCustomerEmail(),
                order.getCreatedAt()
        ));
        return new OrderResponseDTO(
                order.getId(),
                order.getStatus(),
                "Đặt hàng thành công, đơn hàng đang được xử lý",
                System.currentTimeMillis() - start
        );
    }

    @Override
    public List<Order> findAll() {
        return orderRepository.findAll();
    }
}
