package com.shop.apiservice.dto.product;


import lombok.Data;

@Data
public class BrandRequest {
    private String name;
    private String description;
    private String slug;
}

