package com.shop.apiservice.dto.admin.product;

import lombok.Data;

@Data
public class ReviewRequest {
    private Long productId;
    private Long userId;
    private Integer rate;
    private String content;
    private String reply;
}
