package org.example.inventoryservice.models.services;

import org.example.inventoryservice.models.dto.requests.MedicineRequestDTO;
import org.example.inventoryservice.models.entities.Medicine;
import org.example.inventoryservice.models.entities.StockOrder;
import org.example.inventoryservice.models.events.OrderEvent;

import java.util.List;

public interface InventoryService {

    void processOrder(OrderEvent event);

    Medicine createMedicine(MedicineRequestDTO request);

    List<Medicine> findAllMedicines();

    Medicine findMedicineById(Long id);

    List<StockOrder> findAllOrders();

}
