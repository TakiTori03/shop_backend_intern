package com.shop.apiservice.component;

//@Component
//@RequiredArgsConstructor
//@Slf4j
//public class ProductViewBufferTask {
//    private final RedisService redisService;
//    private final KafkaProducerService kafkaProducer;
//
//    @Scheduled(fixedRate = 60000)
//    public void flushViewCountToKafka() {
//        try {
//            Set<String> keys = redisService.getAllViewCountKeys();
//            if (keys == null || keys.isEmpty()) return;
//            log.info("Bắt đầu flush view count cho {} sản phẩm từ Redis sang Kafka", keys.size());
//            for (String key : keys) {
//                try {
//                    Long id = Long.parseLong(key.replace(RedisKeys.VIEW_COUNT_KEY, ""));
//                    Long view = redisService.getViewCount(id);
//
//                    if (view != null && view > 0) {
//                        // Đẩy vào Kafka để Service khác xử lý ghi xuống DB
//                        log.debug("Flushing view count {} for product {}", view, id);
//                        kafkaProducer.sendProductViewEvent(ViewCountEvent.of(id, view));
//                    }
//
//                } catch (Exception e) {
//                    log.error("Lỗi khi xử lý flush cho key {}: {}", key, e.getMessage());
//                }
//            }
//        } catch (Exception e) {
//
//            log.error("Lỗi nghiêm trọng trong ProductViewBufferTask: ", e);
//        }
//
//
//    }
//}
