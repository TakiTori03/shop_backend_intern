package com.shop.searchservice.component;

import com.shop.shopcommon.document.ProductDocument;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ESIndexInitializer {
    private final ElasticsearchOperations esOps;

    @EventListener(ApplicationReadyEvent.class)
    public void initializeIndex() {
        try {
            // Lấy các thao tác quản lý Index cho ProductDocument
            var indexOps = esOps.indexOps(ProductDocument.class);

            if (!indexOps.exists()) {
                log.info("Index 'products' does not exist. Creating now...");

                // 1. Tạo Index dựa trên @Setting (shards, replicas)
                indexOps.create();

                // 2. Tạo Mapping dựa trên @Field (text, keyword, double...)
                var mapping = indexOps.createMapping(ProductDocument.class);
                indexOps.putMapping(mapping);

                log.info("Successfully created Index and Mapping for ProductDocument");
            } else {
                log.info("Index 'products' already exists. Skipping initialization.");
            }
        } catch (Exception e) {
            log.error("Failed to initialize ES Index: {}", e.getMessage());
        }
    }

}
