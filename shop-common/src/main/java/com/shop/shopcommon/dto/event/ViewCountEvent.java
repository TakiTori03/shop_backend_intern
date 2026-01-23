package com.shop.shopcommon.dto.event;

import lombok.Builder;
import lombok.extern.jackson.Jacksonized;

import java.io.Serializable;

@Builder
@Jacksonized
public record ViewCountEvent(
        String slug,
        Long view
) implements Serializable {
}
