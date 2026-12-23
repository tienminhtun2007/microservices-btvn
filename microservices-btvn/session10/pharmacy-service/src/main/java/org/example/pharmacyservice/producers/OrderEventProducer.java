package org.example.pharmacyservice.producers;

import org.example.pharmacyservice.configs.KafkaTopicConfig;
import org.example.pharmacyservice.exceptions.ServiceUnavailableException;
import org.example.pharmacyservice.models.events.OrderEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderEventProducer {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public SendResult<String, Object> send(OrderEvent event) {
        String key = String.valueOf(event.medicineId());
        try {
            SendResult<String, Object> result = kafkaTemplate
                    .send(KafkaTopicConfig.MEDICINE_STOCK_EVENTS, key, event)
                    .get(10, TimeUnit.SECONDS);
            log.info(">>> Đã gửi OrderEvent {} | key={} | partition={} | offset={}",
                    event.orderId(), key,
                    result.getRecordMetadata().partition(),
                    result.getRecordMetadata().offset());
            return result;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new ServiceUnavailableException("Gửi sự kiện bị gián đoạn, vui lòng thử lại");
        } catch (Exception ex) {
            log.error("Không thể gửi OrderEvent {} lên Kafka: {}", event.orderId(), ex.getMessage());
            throw new ServiceUnavailableException("Không thể kết nối Kafka Broker, vui lòng thử lại sau");
        }
    }
}
