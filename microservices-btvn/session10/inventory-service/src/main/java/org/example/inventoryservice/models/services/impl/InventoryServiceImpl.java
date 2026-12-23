package org.example.inventoryservice.models.services.impl;

import org.example.inventoryservice.exceptions.ResourceNotFoundException;
import org.example.inventoryservice.models.constants.StockOrderStatus;
import org.example.inventoryservice.models.dto.requests.MedicineRequestDTO;
import org.example.inventoryservice.models.entities.Medicine;
import org.example.inventoryservice.models.entities.StockOrder;
import org.example.inventoryservice.models.events.OrderEvent;
import org.example.inventoryservice.models.repositories.MedicineRepository;
import org.example.inventoryservice.models.repositories.StockOrderRepository;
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
    private final MedicineRepository medicineRepository;
    private final StockOrderRepository stockOrderRepository;

    @Override
    @Transactional
    public void processOrder(OrderEvent event) {
        if (stockOrderRepository.existsByOrderId(event.orderId())) {
            log.warn("Đơn hàng {} đã được xử lý trước đó, bỏ qua để tránh trừ kho hai lần", event.orderId());
            return;
        }
        StockOrderStatus status;
        if (!medicineRepository.existsById(event.medicineId())) {
            status = StockOrderStatus.REJECTED_MEDICINE_NOT_FOUND;
            log.warn("Không tìm thấy thuốc id={} cho đơn hàng {}", event.medicineId(), event.orderId());
        } else if (medicineRepository.decreaseStock(event.medicineId(), event.quantity()) == 0) {
            status = StockOrderStatus.REJECTED_OUT_OF_STOCK;
            log.warn("Thuốc id={} không đủ tồn kho cho đơn hàng {}", event.medicineId(), event.orderId());
        } else {
            status = StockOrderStatus.COMPLETED;
            log.info(">>> Đã trừ {} sản phẩm của thuốc id={} cho đơn hàng {}", event.quantity(), event.medicineId(), event.orderId());
        }
        stockOrderRepository.save(StockOrder.builder()
                .orderId(event.orderId())
                .medicineId(event.medicineId())
                .quantity(event.quantity())
                .orderedAt(event.timestamp())
                .processedAt(LocalDateTime.now())
                .status(status)
                .build());
    }

    @Override
    public Medicine createMedicine(MedicineRequestDTO request) {
        return medicineRepository.save(Medicine.builder()
                .name(request.name())
                .price(request.price())
                .stock(request.stock())
                .build());
    }

    @Override
    public List<Medicine> findAllMedicines() {
        return medicineRepository.findAll();
    }

    @Override
    public Medicine findMedicineById(Long id) {
        return medicineRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Thuốc với ID " + id + " không tồn tại trên hệ thống!"));
    }

    @Override
    public List<StockOrder> findAllOrders() {
        return stockOrderRepository.findAll();
    }
}
