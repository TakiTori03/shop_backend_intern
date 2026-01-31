package com.shop.shopcommon.util;

import com.shop.shopcommon.constant.AppConstants;
import org.springframework.data.domain.Sort;

public class SortUtil {
    public static Sort parse(String sortKey) {

        String effectiveSort = (sortKey == null || sortKey.isBlank()) ? AppConstants.DEFAULT_SORT : sortKey;


        if ("random".equalsIgnoreCase(effectiveSort)) return Sort.unsorted();

        String[] parts = effectiveSort.split(",");
        String property = parts[0].trim();
        Sort.Direction direction = (parts.length > 1 && "asc".equalsIgnoreCase(parts[1].trim()))
                ? Sort.Direction.ASC : Sort.Direction.DESC;

        return Sort.by(direction, property);
    }
}
