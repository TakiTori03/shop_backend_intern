package com.shop.apiservice.dto.product;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotEmpty;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequest {
    private String name;
    private String sku;
    private BigDecimal price;
    private String thumbnail;
    private String description;
    private List<String> productImgs;
    @JsonProperty("product_stock")
    private Integer productStock;
    @NotEmpty
    private Set<Long> categoryIds;
    @NotEmpty
    private Long brandId;
    private Integer status;
}
