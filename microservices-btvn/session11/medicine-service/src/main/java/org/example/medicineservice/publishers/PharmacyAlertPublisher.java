package org.example.medicineservice.publishers;

import org.example.medicineservice.configs.RedisChannelConfig;
import org.example.medicineservice.models.dto.events.PharmacyAlert;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
public class PharmacyAlertPublisher {
    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    public void publish(PharmacyAlert alert) {
        String json = objectMapper.writeValueAsString(alert);
        Long receivers = stringRedisTemplate.convertAndSend(RedisChannelConfig.PHARMACY_ALERTS, json);
        log.info(">>> Đã publish lên channel {}: {} | số subscriber nhận được: {}",
                RedisChannelConfig.PHARMACY_ALERTS, json, receivers);
    }
}
