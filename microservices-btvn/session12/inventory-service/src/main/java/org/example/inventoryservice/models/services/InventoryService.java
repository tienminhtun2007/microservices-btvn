package org.example.inventoryservice.models.services;

import org.example.inventoryservice.models.entities.Inventory;
import org.example.inventoryservice.models.entities.ProcessedOrder;
import org.example.inventoryservice.models.events.OrderCreatedEvent;

import java.util.List;

public interface InventoryService {

    void process(OrderCreatedEvent event);

    List<Inventory> findAllInventories();

    List<ProcessedOrder> findAllProcessedOrders();

}
