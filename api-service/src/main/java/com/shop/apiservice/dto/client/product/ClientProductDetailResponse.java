package com.shop.apiservice.dto.client.product;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class ClientProductDetailResponse {
    private Long id;
    private String name;
    private String slug;
    private BigDecimal price;
    private String thumbnail;
    private String description;
    private List<String> productImgs;
    private Integer productStock;
    //    private String category;
//    private String brand;
    private Long viewCount;
    private Integer status;
}
