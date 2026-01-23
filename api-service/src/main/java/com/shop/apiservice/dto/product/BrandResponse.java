package com.shop.apiservice.dto.product;

import lombok.Data;

import java.time.Instant;

@Data
public class BrandResponse {
    private Long id;
    private Instant createdAt;
    private Instant updatedAt;
    private String name;
    private String description;
    private String slug;

}
