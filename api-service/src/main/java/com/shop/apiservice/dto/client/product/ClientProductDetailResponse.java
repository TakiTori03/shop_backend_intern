package com.shop.apiservice.dto.client.product;

import com.shop.shopcommon.dto.TimeResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@EqualsAndHashCode(callSuper = true)
@Data
public class ClientProductDetailResponse extends TimeResponse {
    private Long id;
    private String name;
    private String slug;
    private String sku;
    private BigDecimal price;
    private String thumbnail;
    private String description;
    private List<String> productImgs;
    private Integer productStock;
    private ClientBrandResponse brand;
    private Set<ClientCategoryResponse> categories;
    private Long viewCount;
    private Integer status;
    private Double averageRate;
    private Long totalReviews;
}
