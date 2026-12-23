package org.example.inventoryservice.models.repositories;

import org.example.inventoryservice.models.entities.StockOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StockOrderRepository extends JpaRepository<StockOrder, Long> {

    boolean existsByOrderId(String orderId);

}
