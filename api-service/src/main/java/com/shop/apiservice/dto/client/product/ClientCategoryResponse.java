package com.shop.apiservice.dto.client.product;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientCategoryResponse {
    private String name;
    private String slug;
}
