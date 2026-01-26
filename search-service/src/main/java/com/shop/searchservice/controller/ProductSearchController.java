package com.shop.searchservice.controller;

import com.shop.searchservice.dto.ClientProductSearchResponse;
import com.shop.searchservice.service.ProductSearchService;
import com.shop.shopcommon.constant.AppConstants;
import com.shop.shopcommon.dto.ListResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/search")
@RequiredArgsConstructor
@Slf4j
public class ProductSearchController {
    private final ProductSearchService searchService;

    @GetMapping("/products")
    public ResponseEntity<ListResponse<ClientProductSearchResponse>> search(
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(name = "page", defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(name = "size", defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(name = "filter", required = false) String filter,
            @RequestParam(name = "sort", required = false) String sort,
            @RequestParam(name = "saleable", defaultValue = "true") boolean saleable,
            @RequestParam(name = "newable", defaultValue = "false") boolean newable) {

        log.info("REST request to search products. Query: [{}], Filter: [{}], Sort: [{}]", query, filter, sort);

        Page<ClientProductSearchResponse> response = searchService.getAllProducts(
                page, size, filter, sort, query, saleable, newable
        );

        // Trả về ListResponse có kèm Metadata (totalElements, totalPages,...)
        return ResponseEntity.ok(ListResponse.of(response.getContent(), response));
    }
}
