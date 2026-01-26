package com.shop.apiservice.controller.client;

import com.shop.apiservice.dto.client.product.ClientProductDetailResponse;
import com.shop.apiservice.dto.client.product.ClientProductReponse;
import com.shop.apiservice.service.ProductService;
import com.shop.shopcommon.constant.AppConstants;
import com.shop.shopcommon.dto.ApiResponse;
import com.shop.shopcommon.dto.ListResponse;
import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/client-api/v1/products")
@RequiredArgsConstructor
@Slf4j
public class ClientProductController {

    private final ProductService productService;

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAllProducts(
            @RequestParam(name = "page", defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(name = "size", defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(name = "filter", required = false) @Nullable String filter,
            @RequestParam(name = "sort", required = false) @Nullable String sort,
            @RequestParam(name = "search", required = false) @Nullable String search,
            @RequestParam(name = "saleable", required = false) Boolean saleable,
            @RequestParam(name = "newable", required = false) Boolean newable) {

        Page<ClientProductReponse> products = productService.getAllProducts(page, size, filter, sort, search, saleable, newable);
        return ResponseEntity.ok(ApiResponse.<ListResponse<ClientProductReponse>>builder()
                .success(true)
                .payload(ListResponse.of(products.getContent(), products))
                .build());
    }

    @GetMapping("/{slug}")
    public ResponseEntity<ApiResponse<?>> getProduct(@PathVariable String slug) {
        ClientProductDetailResponse product = productService.getProductBySlug(slug);
        return ResponseEntity.ok(ApiResponse.<ClientProductDetailResponse>builder()
                .success(true)
                .payload(product)
                .build());
    }

}
