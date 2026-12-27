package org.example.inventoryservice.consumers;

import org.example.inventoryservice.models.events.OrderCreatedEvent;
import org.example.inventoryservice.models.services.InventoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderInventoryConsumer {
    private final InventoryService inventoryService;

    @KafkaListener(topics = "order-events", groupId = "inventory-group")
    public void listen(ConsumerRecord<String, OrderCreatedEvent> record) {
        log.info(">>> [inventory-service] Nhận đơn #{} | partition={} | offset={}",
                record.value().orderId(), record.partition(), record.offset());
        inventoryService.process(record.value());
    }
}
