package com.shop.apiservice.controller.client;

import com.shop.apiservice.component.LocalizationUtil;
import com.shop.apiservice.dto.client.product.ClientProductDetailResponse;
import com.shop.apiservice.dto.client.product.ClientProductResponse;
import com.shop.apiservice.service.ProductService;
import com.shop.shopcommon.constant.AppConstants;
import com.shop.shopcommon.constant.MessageKeys;
import com.shop.shopcommon.dto.ApiResponse;
import com.shop.shopcommon.dto.ListResponse;
import com.shop.shopcommon.dto.search.ProductSearchDTO;
import com.shop.shopcommon.grpc.ProductSearchRequest;
import com.shop.shopcommon.grpc.ProductSearchResponse;
import com.shop.shopcommon.grpc.ProductSearchServiceGrpc;
import jakarta.annotation.Nullable;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;


@RestController
@RequestMapping("/client-api/v1/products")
@Slf4j
public class ClientProductController {

    private final ProductService productService;


    private final ProductSearchServiceGrpc.ProductSearchServiceBlockingStub searchStub;

    public ClientProductController(ProductService productService, ProductSearchServiceGrpc.ProductSearchServiceBlockingStub searchStu) {
        this.productService = productService;
        this.searchStub = searchStu;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAllProducts(
            @RequestParam(name = "page", defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(name = "size", defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(name = "filter", required = false) @Nullable String filter,
            @RequestParam(name = "sort", required = false) @Nullable String sort,
            @RequestParam(name = "search", required = false) @Nullable String search,
            @RequestParam(name = "saleable", required = false) Boolean saleable,
            @RequestParam(name = "newable", required = false) Boolean newable) {

        Page<ClientProductResponse> response = productService.getAllProducts(page, size, filter, sort, search, saleable, newable);
        return ResponseEntity.ok(ApiResponse.<ListResponse<ClientProductResponse>>builder()
                .success(true)
                .message(LocalizationUtil.toLocale(MessageKeys.GET_ALL_PRODUCT_SUCCESS))
                .payload(ListResponse.of(response.getContent(), response))
                .build());
    }

    @GetMapping("/{slug}")
    public ResponseEntity<ApiResponse<?>> getProduct(@PathVariable String slug) {
        ClientProductDetailResponse product = productService.getProductBySlug(slug);
        return ResponseEntity.ok(ApiResponse.<ClientProductDetailResponse>builder()
                .success(true)
                .message(LocalizationUtil.toLocale(MessageKeys.GET_INFORMATION_SUCCESS))
                .payload(product)
                .build());
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<?>> search(
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(name = "page", defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(name = "size", defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(name = "filter", required = false) String filter,
            @RequestParam(name = "sort", required = false) String sort,
            @RequestParam(name = "saleable", defaultValue = "true") boolean saleable,
            @RequestParam(name = "newable", defaultValue = "false") boolean newable) {

        log.info("REST request to search products. Query: [{}], Filter: [{}], Sort: [{}]", query, filter, sort);

        ProductSearchResponse grpcResponse = searchStub.searchProducts(ProductSearchRequest.newBuilder()
                .setQ(query == null ? "" : query)
                .setPage(page)
                .setSize(size)
                .setFilter(filter == null ? "" : filter)
                .setSort(sort == null ? "" : sort)
                .setSaleable(saleable)
                .setNewable(newable)
                .build());

        ListResponse<ProductSearchDTO> response = ListResponse.of(
                grpcResponse.getProductsList().stream().map(grpcProduct ->
                        ProductSearchDTO.builder()
                                .id(grpcProduct.getId())
                                .name(grpcProduct.getName())
                                .slug(grpcProduct.getSlug())
                                .price(BigDecimal.valueOf(grpcProduct.getPrice()))
                                .thumbnail(grpcProduct.getThumbnail())
                                .brand(grpcProduct.getBrand())
                                .categories(grpcProduct.getCategoriesList())
                                .viewCount(grpcProduct.getViewCount())
                                .status(grpcProduct.getStatus())
                                .createdAt(Instant.parse(grpcProduct.getCreatedAt()))
                                .build()).toList(),
                grpcResponse.getPageNumber(),
                grpcResponse.getPageSize(),
                grpcResponse.getTotalElements(),
                grpcResponse.getTotalPages(),
                grpcResponse.getIsLast()
        );

        return ResponseEntity.ok(ApiResponse.<ListResponse<ProductSearchDTO>>builder()
                .success(true)
                .payload(response)
                .build());
    }
}
