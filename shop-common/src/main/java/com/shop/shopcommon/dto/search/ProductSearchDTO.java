package com.shop.shopcommon.dto.search;

import com.shop.shopcommon.entity.Category;
import com.shop.shopcommon.entity.Product;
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
public class ProductSearchDTO implements Serializable {
    private String id;
    private String name;
    private String slug;
    private BigDecimal price;
    private String thumbnail;

    private String brandName;
    private List<String> categories;

    private Long viewCount;

    private Integer status;

    private Boolean isDeleted;
    private Instant createdAt;


    public ProductSearchDTO(Product product) {
        this.id = product.getId().toString();
        this.name = product.getName();
        this.slug = product.getSlug();
        this.price = product.getPrice();
        this.thumbnail = product.getThumbnail();
        this.brandName = product.getBrand().getName();
        this.categories = product.getCategories().stream().map(Category::getName).toList();
       
        this.viewCount = product.getViewCount();

        this.isDeleted = product.isDeleted();
        this.createdAt = product.getCreatedAt();
        this.status = product.getStatus();
    }
}
