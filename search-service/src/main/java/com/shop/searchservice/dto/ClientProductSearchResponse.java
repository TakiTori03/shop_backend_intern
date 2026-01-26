package com.shop.searchservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientProductSearchResponse {
    private String id;
    private String name;
    private String slug;
    private String sku;
    private BigDecimal price;
    private String thumbnail;

    private String brandName;
    private List<String> categories;

    private Long viewCount;
    private Integer stockStatus;
}
