package com.shop.workerservice.consumer;

import com.shop.shopcommon.constant.EntityActionType;
import com.shop.shopcommon.constant.KafkaTopics;
import com.shop.shopcommon.document.ProductDocument;
import com.shop.shopcommon.dto.event.ProductChangedEvent;
import com.shop.shopcommon.dto.search.ProductSearchDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ESChangedConsumer {
    private final ElasticsearchOperations esOps;

    @KafkaListener(topics = KafkaTopics.ESCHANGED_TOPIC, groupId = "shop-worker-group")
    public void listen(ProductChangedEvent event) {
        log.info("Worker received a new event: {} for Product : {}", event.type(), event.product().getId());
        try {
            ProductSearchDTO dto = event.product();
            if (event.type() == EntityActionType.DELETED || Boolean.TRUE.equals(dto.getIsDeleted())) {
                esOps.delete(dto.getId(), ProductDocument.class);
                log.info("Product with id: {} has been deleted from ES", dto.getId());
                return;
            }

            ProductDocument doc = mapToDocument(dto);
            esOps.save(doc);
            log.info("Successfully indexed Product ID {} to ES", dto.getId());
        } catch (Exception e) {
            log.error("Error syncing to Elasticsearch: {}", e.getMessage());
            throw new RuntimeException(e);
        }


    }

    private ProductDocument mapToDocument(ProductSearchDTO dto) {
        ProductDocument doc = new ProductDocument();
        doc.setId(dto.getId());
        doc.setName(dto.getName());
        doc.setSlug(dto.getSlug());
        doc.setPrice(dto.getPrice());
        doc.setBrand(dto.getBrand());
        doc.setCategories(dto.getCategories());
        doc.setViewCount(dto.getViewCount());
        doc.setStatus(dto.getStatus());
        doc.setDeleted(dto.getIsDeleted());
        doc.setCreatedAt(dto.getCreatedAt());
        doc.setThumbnail(dto.getThumbnail());
        return doc;
    }
}
