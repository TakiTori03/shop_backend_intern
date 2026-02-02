package com.shop.apiservice.dto.client.product;

import lombok.Data;

@Data
public class ClientReviewResponse {
    private Long id;
    private Long userId;
    private Long productId;
    private Integer rate;
    private String content;
    private String reply;
}
