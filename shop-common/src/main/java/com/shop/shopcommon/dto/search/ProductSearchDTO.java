package com.shop.shopcommon.dto.search;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.shop.shopcommon.entity.Category;
import com.shop.shopcommon.entity.Product;
import com.shop.shopcommon.util.DateUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductSearchDTO implements Serializable {
    private String id;
    private String name;
    private String slug;
    private BigDecimal price;
    private String thumbnail;

    private String brand;
    private List<String> categories;

    private Long viewCount;

    private Integer status;

    private Boolean isDeleted;

    @JsonDeserialize(using = DateUtil.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Instant createdAt;


    public ProductSearchDTO(Product product) {
        this.id = product.getId().toString();
        this.name = product.getName();
        this.slug = product.getSlug();
        this.price = product.getPrice();
        this.thumbnail = product.getThumbnail();
        this.brand = product.getBrand().getName();
        this.categories = product.getCategories().stream().map(Category::getName).toList();
        this.viewCount = product.getViewCount();
        this.isDeleted = product.isDeleted();
        this.createdAt = product.getCreatedAt();
        this.status = product.getStatus();
    }
}
