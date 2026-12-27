package org.example.promotionservice.publishers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PromotionPublisher {
    public static final String PROMOTION_UPDATES = "promotion-updates";

    private final StringRedisTemplate stringRedisTemplate;

    public Long publish(Long productId) {
        Long receivers = stringRedisTemplate.convertAndSend(PROMOTION_UPDATES, String.valueOf(productId));
        log.info(">>> Đã publish productId={} lên channel {} | số subscriber nhận: {}", productId, PROMOTION_UPDATES, receivers);
        return receivers;
    }
}
