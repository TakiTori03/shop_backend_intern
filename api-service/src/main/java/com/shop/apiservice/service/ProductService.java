package com.shop.apiservice.service;

import com.shop.apiservice.dto.client.product.ClientProductDetailResponse;
import com.shop.apiservice.dto.client.product.ClientProductResponse;
import com.shop.apiservice.dto.admin.product.ProductRequest;
import com.shop.apiservice.dto.admin.product.ProductResponse;
import org.springframework.data.domain.Page;

public interface ProductService {
    public Page<ClientProductResponse> getAllProducts(
            int page, int size, String filter, String sort,
            String search, Boolean saleable, Boolean newable);

    public Page<ProductResponse> getAllProductsForAdmin(
            int page, int size, String filter, String sort,
            String search, Integer status, Boolean showDeleted);

    public ProductResponse getProductById(Long id);

    public ClientProductDetailResponse getProductBySlug(String slug);

    public ProductResponse createProduct(ProductRequest request);

    public ProductResponse updateProduct(Long id, ProductRequest request);

    public void softDeleteProduct(Long id);
}
