package org.example.pharmacyservice.models.services.impl;

import org.example.pharmacyservice.configs.KafkaTopicConfig;
import org.example.pharmacyservice.models.dto.requests.CheckoutRequestDTO;
import org.example.pharmacyservice.models.dto.responses.CheckoutResponseDTO;
import org.example.pharmacyservice.models.events.OrderEvent;
import org.example.pharmacyservice.models.services.CheckoutService;
import org.example.pharmacyservice.producers.OrderEventProducer;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CheckoutServiceImpl implements CheckoutService {
    private final OrderEventProducer orderEventProducer;

    @Override
    public CheckoutResponseDTO checkout(CheckoutRequestDTO request) {
        OrderEvent event = new OrderEvent(
                "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                request.medicineId(),
                request.quantity(),
                LocalDateTime.now()
        );
        SendResult<String, Object> result = orderEventProducer.send(event);
        return new CheckoutResponseDTO(
                "Thanh toán thành công, đơn hàng " + event.orderId() + " đang được xử lý",
                event,
                KafkaTopicConfig.MEDICINE_STOCK_EVENTS,
                result.getRecordMetadata().partition(),
                result.getRecordMetadata().offset()
        );
    }
}
