package com.shop.shopcommon.dto.event;

import com.shop.shopcommon.constant.EntityActionType;
import com.shop.shopcommon.dto.search.ProductSearchDTO;

import java.io.Serializable;

public record ProductChangedEvent(
        EntityActionType type,
        ProductSearchDTO product,
        long timestamp
) implements Serializable {
    public static ProductChangedEvent of(EntityActionType action, ProductSearchDTO dto) {
        return new ProductChangedEvent(action, dto, System.currentTimeMillis());
    }
}
