package com.shop.apiservice.dto.client.product;

import lombok.Data;

@Data
public class ClientReviewRequest {
    private Integer rate;
    private String content;

}
