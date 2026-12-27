package org.example.inventoryservice.models.services.impl;

import org.example.inventoryservice.models.entities.Inventory;
import org.example.inventoryservice.models.entities.ProcessedOrder;
import org.example.inventoryservice.models.events.OrderCreatedEvent;
import org.example.inventoryservice.models.repositories.InventoryRepository;
import org.example.inventoryservice.models.repositories.ProcessedOrderRepository;
import org.example.inventoryservice.models.services.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class InventoryServiceImpl implements InventoryService {
    private final InventoryRepository inventoryRepository;
    private final ProcessedOrderRepository processedOrderRepository;

    @Override
    @Transactional
    public void process(OrderCreatedEvent event) {
        if (processedOrderRepository.existsById(event.orderId())) {
            log.warn("Đơn #{} đã được xử lý, bỏ qua", event.orderId());
            return;
        }
        String result;
        if (!inventoryRepository.existsById(event.productId())) {
            result = "PRODUCT_NOT_FOUND";
        } else if (inventoryRepository.decrease(event.productId(), event.quantity()) == 0) {
            result = "OUT_OF_STOCK";
        } else {
            result = "DEDUCTED";
        }
        log.info("Đơn #{}: sản phẩm id={} số lượng={} -> {}", event.orderId(), event.productId(), event.quantity(), result);
        processedOrderRepository.save(ProcessedOrder.builder()
                .orderId(event.orderId())
                .productId(event.productId())
                .quantity(event.quantity())
                .result(result)
                .processedAt(LocalDateTime.now())
                .build());
    }

    @Override
    public List<Inventory> findAllInventories() {
        return inventoryRepository.findAll();
    }

    @Override
    public List<ProcessedOrder> findAllProcessedOrders() {
        return processedOrderRepository.findAll();
    }
}
