package com.shop.apiservice.dto.admin.product;

import com.shop.shopcommon.dto.TimeResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class ReviewResponse extends TimeResponse {
    private Long id;
    private Long productId;
    private Long userId;
    private Integer rate;
    private String content;
    private String reply;
}
