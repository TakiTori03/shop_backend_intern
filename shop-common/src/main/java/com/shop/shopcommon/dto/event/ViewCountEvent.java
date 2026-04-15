package com.shop.shopcommon.dto.event;

import java.io.Serializable;


public record ViewCountEvent(
        Long productId,
        Long view
) implements Serializable {
    public static ViewCountEvent of(Long productId, Long view) {
        return new ViewCountEvent(productId, view);
    }
}
