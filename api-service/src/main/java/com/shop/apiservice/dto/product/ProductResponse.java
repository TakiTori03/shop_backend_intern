package com.shop.apiservice.dto.product;

import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {
    private Long id;
    private String name;
    private String slug;
    private String sku;
    private BigDecimal price;
    private String thumbnail;
    private String description;
    private List<String> productImgs;
    private Integer productStock;
    private Long viewCount;
    private Integer status;

    private Set<CategoryResponse> categories;
    private BrandResponse brand;

    private Instant createdAt;
    private Instant updatedAt;

    private boolean isDeleted;


}
