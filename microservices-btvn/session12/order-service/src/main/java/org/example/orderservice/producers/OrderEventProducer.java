package org.example.orderservice.producers;

import org.example.orderservice.configs.KafkaTopicConfig;
import org.example.orderservice.models.events.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventProducer {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void send(OrderCreatedEvent event) {
        kafkaTemplate.send(KafkaTopicConfig.ORDER_EVENTS, String.valueOf(event.productId()), event)
                .whenComplete((result, error) -> {
                    if (error != null) {
                        log.error("Không gửi được OrderCreatedEvent #{}: {}", event.orderId(), error.getMessage());
                    } else {
                        log.info(">>> Đã gửi OrderCreatedEvent #{} | partition={} | offset={}",
                                event.orderId(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    }
                });
    }
}
