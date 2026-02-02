package com.shop.apiservice.controller.admin;

import com.shop.apiservice.dto.admin.product.ProductRequest;
import com.shop.apiservice.dto.admin.product.ProductResponse;
import com.shop.apiservice.service.ProductService;
import com.shop.shopcommon.constant.AppConstants;
import com.shop.shopcommon.dto.ApiResponse;
import com.shop.shopcommon.dto.ListResponse;
import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAllProductsForAdmin(
            @RequestParam(name = "page", defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(name = "size", defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(name = "filter", required = false) @Nullable String filter,
            @RequestParam(name = "sort", required = false) @Nullable String sort,
            @RequestParam(name = "search", required = false) @Nullable String search,
            @RequestParam(name = "status", required = false) Integer status,
            @RequestParam(name = "isDeleted", required = false) Boolean showDeleted) {

        Page<ProductResponse> response = productService.getAllProductsForAdmin(page, size, filter, sort, search, status, showDeleted);

        return ResponseEntity.ok(ApiResponse.<ListResponse<ProductResponse>>builder()
                .success(true)
                .payload(ListResponse.of(response.getContent(), response))
                .build());
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> createProduct(@RequestBody ProductRequest request) {
        ProductResponse product = productService.createProduct(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<ProductResponse>builder()
                        .success(true)
                        .payload(product)
                        .build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> getProductDetail(@PathVariable Long id) {
        ProductResponse product = productService.getProductById(id);
        return ResponseEntity.ok(ApiResponse.<ProductResponse>builder()
                .success(true)
                .payload(product)
                .build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updateProduct(
            @PathVariable Long id,
            @RequestBody ProductRequest request) {
        ProductResponse response = productService.updateProduct(id, request);
        return ResponseEntity.ok(ApiResponse.<ProductResponse>builder()
                .success(true)
                .payload(response)
                .build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> softDeleteProduct(@PathVariable Long id) {
        productService.softDeleteProduct(id);
        return ResponseEntity.ok(ApiResponse.builder().success(true).build());
    }
}
