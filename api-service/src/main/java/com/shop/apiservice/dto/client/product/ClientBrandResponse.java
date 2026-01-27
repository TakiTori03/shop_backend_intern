package com.shop.apiservice.dto.client.product;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ClientBrandResponse {
    private String name;
    private String slug;
}
