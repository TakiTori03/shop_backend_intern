package com.shop.apiservice.service;

import com.shop.apiservice.dto.client.ClientProductDetailResponse;
import com.shop.apiservice.dto.client.ClientProductReponse;
import org.springframework.data.domain.Page;

public interface ProductService {
    public Page<ClientProductReponse> getAllProducts(
            int page, int size, String filter, String sortKey,
            String search, boolean saleable, boolean newable);

    public ClientProductDetailResponse getProductBySlug(String slug);
}
