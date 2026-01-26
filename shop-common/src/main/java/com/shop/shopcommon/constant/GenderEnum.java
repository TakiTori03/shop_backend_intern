package com.shop.shopcommon.constant;

import java.util.Arrays;

public enum GenderEnum {
    MALE,
    FEMALE,
    OTHER;

    public static GenderEnum fromString(String value) {
        return Arrays.stream(GenderEnum.values())
                .filter(g -> g.name().equalsIgnoreCase(value))
                .findFirst()
                .orElse(GenderEnum.OTHER);
    }
}
