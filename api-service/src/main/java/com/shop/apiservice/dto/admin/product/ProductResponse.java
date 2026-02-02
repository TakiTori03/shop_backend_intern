package com.shop.apiservice.dto.admin.product;

import com.shop.shopcommon.dto.TimeResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@EqualsAndHashCode(callSuper = true)
@Data
public class ProductResponse extends TimeResponse {
    private Long id;
    private String name;
    private String slug;
    private String sku;
    private BigDecimal price;
    private String thumbnail;
    private String description;
    private List<String> productImgs;
    private Integer productStock;
    private Long viewCount;
    private Integer status;

    private Set<CategoryResponse> categories;
    private BrandResponse brand;


    private boolean isDeleted;


}
