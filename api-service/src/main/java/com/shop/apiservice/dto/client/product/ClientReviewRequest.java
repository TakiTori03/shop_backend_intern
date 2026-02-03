package com.shop.apiservice.dto.client.product;

import com.shop.shopcommon.constant.MessageKeys;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ClientReviewRequest {
    @NotNull(message = MessageKeys.REVIEW_RATE_REQUIRED)
    @Min(1)
    @Max(5)
    private Integer rate;

    @NotBlank(message = MessageKeys.REVIEW_CONTENT_REQUIRED)
    @Size(min = 10, max = 1000)
    private String content;

}
