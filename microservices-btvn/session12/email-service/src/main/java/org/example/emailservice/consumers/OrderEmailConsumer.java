package org.example.emailservice.consumers;

import org.example.emailservice.models.events.OrderCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class OrderEmailConsumer {

    @KafkaListener(topics = "order-events", groupId = "email-group")
    public void listen(ConsumerRecord<String, OrderCreatedEvent> record) throws InterruptedException {
        OrderCreatedEvent event = record.value();
        log.info(">>> [email-service] Nhận đơn #{} | partition={} | offset={}", event.orderId(), record.partition(), record.offset());
        Thread.sleep(2000);
        log.info("Đã gửi email xác nhận đơn hàng #{} tới {} (sản phẩm id={}, số lượng={})",
                event.orderId(), event.customerEmail(), event.productId(), event.quantity());
    }
}
