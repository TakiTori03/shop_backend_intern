package com.shop.apiservice.dto.admin.product;

import com.shop.shopcommon.dto.TimeResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class BrandResponse extends TimeResponse {
    private Long id;
    private String name;
    private String description;
    private String slug;

}
