package org.example.inventoryservice.consumers;

import org.example.inventoryservice.models.events.OrderEvent;
import org.example.inventoryservice.models.services.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventConsumer {
    private final InventoryService inventoryService;

    @KafkaListener(topics = "medicine-stock-events", groupId = "inventory-group")
    public void listen(ConsumerRecord<String, OrderEvent> record) {
        OrderEvent event = record.value();
        log.info(">>> [inventory-service] Nhận OrderEvent {} | medicineId={} | quantity={} | partition={} | offset={}",
                event.orderId(), event.medicineId(), event.quantity(), record.partition(), record.offset());
        inventoryService.processOrder(event);
    }
}
