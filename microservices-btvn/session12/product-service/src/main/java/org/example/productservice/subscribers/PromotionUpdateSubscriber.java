package org.example.productservice.subscribers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PromotionUpdateSubscriber {
    private final CacheManager cacheManager;

    public void onMessage(String message) {
        Long productId = Long.valueOf(message.trim());
        Cache cache = cacheManager.getCache("products");
        if (cache != null) {
            cache.evict(productId);
        }
        log.info(">>> [promotion-updates] Nhận productId={} -> đã xóa cache products::{}", productId, productId);
    }
}
