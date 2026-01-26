package com.shop.apiservice.dto.product;

import com.shop.shopcommon.dto.TimeResponse;
import lombok.Data;

@Data
public class BrandResponse extends TimeResponse {
    private Long id;
    private String name;
    private String description;
    private String slug;

}
