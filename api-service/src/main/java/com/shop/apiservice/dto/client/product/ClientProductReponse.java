package com.shop.apiservice.dto.client.product;

import lombok.Data;

import java.math.BigDecimal;
import java.util.Set;

@Data
public class ClientProductReponse {
    private Long id;
    private String name;
    private String slug;
    private BigDecimal price;
    private String thumbnail;
    private ClientBrandResponse brand;
    private Set<ClientCategoryResponse> categories;
    private boolean isAvailable;
  
}
