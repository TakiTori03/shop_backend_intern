package com.shop.apiservice.dto.admin.product;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Data
public class ProductManualDTO {
    private String name;
    private String sku;
    private BigDecimal price;
    private String thumbnail;
    private String description;
    private List<String> productImgs;
    @JsonProperty("product_stock")
    private Integer productStock;
    @NotEmpty
    private Set<String> categoryNames;
    @NotEmpty
    private String brandName;
    private Integer status;
}
