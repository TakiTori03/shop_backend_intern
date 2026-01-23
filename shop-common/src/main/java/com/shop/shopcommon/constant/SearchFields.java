package com.shop.shopcommon.constant;

import java.util.List;

public interface SearchFields {
    List<String> CATEGORY = List.of(
            "name",
            "slug",
            "description");
    List<String> BRAND = List.of(
            "name",
            "description");

    List<String> REVIEW = List.of(
            "id");
    
    List<String> USER = List.of(
            "email",
            "name",
            "phoneNumber",
            "address");
    List<String> PRODUCT = List.of(
            "name",
            "slug",
            "description",
            "category.name",
            "brand.name",
            "status",
            "price"
    );
    List<String> ROLE = List.of(
            "name",
            "permission");
}
