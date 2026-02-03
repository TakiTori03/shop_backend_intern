package com.shop.apiservice.dto.client.product;

import com.shop.shopcommon.dto.TimeResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Set;

@EqualsAndHashCode(callSuper = true)
@Data
public class ClientProductResponse extends TimeResponse {
    private Long id;
    private String name;
    private String slug;
    private BigDecimal price;
    private String thumbnail;
    private ClientBrandResponse brand;
    private Set<ClientCategoryResponse> categories;
    private boolean isAvailable;

}
