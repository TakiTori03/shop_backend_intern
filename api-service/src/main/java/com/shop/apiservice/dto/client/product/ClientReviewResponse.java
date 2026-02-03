package com.shop.apiservice.dto.client.product;

import com.shop.shopcommon.dto.TimeResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class ClientReviewResponse extends TimeResponse {
    private Long id;
    private Long userId;
    private Long productId;
    private Integer rate;
    private String content;
    private String reply;
}
