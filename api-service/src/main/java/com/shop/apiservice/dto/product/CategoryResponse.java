package com.shop.apiservice.dto.product;

import lombok.Data;

import java.time.Instant;

@Data
public class CategoryResponse {
    private Long id;
    private Instant createdAt;
    private Instant updatedAt;
    private String name;
    private String slug;
    private String description;
    private String thumbnail;
}
