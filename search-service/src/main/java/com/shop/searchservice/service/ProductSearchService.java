package com.shop.searchservice.service;


import com.shop.searchservice.dto.ClientProductSearchResponse;
import org.springframework.data.domain.Page;

public interface ProductSearchService {

    public Page<ClientProductSearchResponse> getAllProducts(
            int page, int size, String filter, String sort,
            String search, boolean saleable, boolean newable);
}
