package com.shop.shopcommon.dto.event;

import java.io.Serializable;


public record ViewCountEvent(
        String slug,
        Long view
) implements Serializable {
    public static ViewCountEvent of(String slug, Long view) {
        return new ViewCountEvent(slug, view);
    }
}
