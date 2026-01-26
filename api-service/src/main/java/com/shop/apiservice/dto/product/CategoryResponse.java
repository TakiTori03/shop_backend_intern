package com.shop.apiservice.dto.product;

import com.shop.shopcommon.dto.TimeResponse;
import lombok.Data;

@Data
public class CategoryResponse extends TimeResponse {
    private Long id;

    private String name;
    private String slug;
    private String description;
    private String thumbnail;
}
