package com.shop.apiservice.component;

import com.shop.apiservice.integration.kafka.KafkaProducerService;
import com.shop.apiservice.integration.redis.RedisService;
import com.shop.shopcommon.constant.RedisKeys;
import com.shop.shopcommon.dto.event.ViewCountEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProductViewBufferTask {
    private final RedisService redisService;
    private final KafkaProducerService kafkaProducer;

    @Scheduled(fixedRate = 10000)
    public void flushViewCountToKafka() {
        try {
            Set<String> keys = redisService.getAllViewCountKeys();
            if (keys == null || keys.isEmpty()) return;
            log.info("Bắt đầu flush view count cho {} sản phẩm từ Redis sang Kafka", keys.size());
            for (String key : keys) {
                try {
                    String slug = key.replace(RedisKeys.VIEW_COUNT_KEY, "");
                    Long views = redisService.getViewCountAndClear(key);

                    if (views != null && views > 0) {
                        // Đẩy vào Kafka để Service khác xử lý ghi xuống DB
                        log.debug("Flushing view count {} for product {}", views, slug);
                        kafkaProducer.sendProductViewEvent(new ViewCountEvent(slug, views));
                    }

                } catch (Exception e) {
                    log.error("Lỗi khi xử lý flush cho key {}: {}", key, e.getMessage());
                }
            }
        } catch (Exception e) {

            log.error("Lỗi nghiêm trọng trong ProductViewBufferTask: ", e);
        }


    }
}
