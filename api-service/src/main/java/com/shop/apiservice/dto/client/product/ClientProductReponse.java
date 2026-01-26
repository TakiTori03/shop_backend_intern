package com.shop.apiservice.dto.client.product;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ClientProductReponse {
    private Long id;
    private String name;
    private String slug;
    private String sku;
    private BigDecimal price;
    private String thumbnail;


//    private String brandName;
//    private List<String> categories;


    private Integer productStock;
    private Long viewCount;
}
