package org.example.notificationservice.consumers;

import org.example.notificationservice.models.events.OrderEvent;
import org.example.notificationservice.models.services.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderNotificationConsumer {
    private final NotificationService notificationService;

    @KafkaListener(topics = "medicine-stock-events", groupId = "notification-group")
    public void listen(ConsumerRecord<String, OrderEvent> record) {
        log.info(">>> [notification-service] Nhận OrderEvent {} | partition={} | offset={}",
                record.value().orderId(), record.partition(), record.offset());
        notificationService.sendInvoice(record.value());
    }
}
