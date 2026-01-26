package com.shop.apiservice.dto.product;

import com.shop.shopcommon.dto.TimeResponse;
import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReviewResponse extends TimeResponse {
    private Long id;
    private Long productId;
    private Long userId;
    private Integer rate;
    private String content;
    private String reply;
}
