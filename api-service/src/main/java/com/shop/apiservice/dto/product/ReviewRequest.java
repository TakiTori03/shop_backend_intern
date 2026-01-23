package com.shop.apiservice.dto.product;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewRequest {
    private Long productId;
    private Long userId;
    private Integer rate;
    private String content;
    private String reply;
}
