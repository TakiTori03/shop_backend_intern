package com.shop.searchservice.service;


import org.springframework.data.domain.Page;

public interface ProductSearchService {

    public Page<com.shop.shopcommon.dto.search.ProductSearchDTO> getAllProducts(
            int page, int size, String filter, String sort,
            String search, boolean saleable, boolean newable);
}
