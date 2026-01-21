package com.shop.apiservice.dto.client;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ClientProductReponse {
    private Long id;
    private String name;
    private String slug;
    private BigDecimal price;
    private String thumbnail;
    //    private String category;
//    private String brand;
    private Integer productStock;
    private Long viewCount;
}
