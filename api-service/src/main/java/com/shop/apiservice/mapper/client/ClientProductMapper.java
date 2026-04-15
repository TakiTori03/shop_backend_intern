package com.shop.apiservice.mapper.client;

import com.shop.apiservice.dto.client.product.ClientBrandResponse;
import com.shop.apiservice.dto.client.product.ClientCategoryResponse;
import com.shop.apiservice.dto.client.product.ClientProductDetailResponse;
import com.shop.apiservice.dto.client.product.ClientProductResponse;
import com.shop.shopcommon.entity.Product;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.stream.Collectors;

@Component
public class ClientProductMapper {

    public ClientProductResponse toListedResponse(Product product) {
        ClientProductResponse response = new ClientProductResponse();
        response.setId(product.getId());
        response.setName(product.getName());
        response.setPrice(product.getPrice());
        response.setThumbnail(product.getThumbnail());
        response.setSlug(product.getSlug());
        response.setAvailable(product.getProductStock() > 0);
        response.setBrand(new ClientBrandResponse(product.getBrand().getName(), product.getBrand().getSlug()));
        response.setCategories(product.getCategories().stream().map(category -> new ClientCategoryResponse(category.getName(), category.getSlug())).collect(Collectors.toSet()));
//        response.setCreatedAt(product.getCreatedAt());
//        response.setUpdatedAt(product.getUpdatedAt());
        return response;
    }


    public ClientProductDetailResponse toDetailResponse(Product product) {
        ClientProductDetailResponse response = new ClientProductDetailResponse();
        response.setId(product.getId());
        response.setName(product.getName());
        response.setPrice(product.getPrice());
        response.setThumbnail(product.getThumbnail());
        response.setSlug(product.getSlug());
        response.setSku(product.getSku());
        response.setProductStock(product.getProductStock());
        response.setViewCount(product.getViewCount());
        response.setStatus(product.getStatus());
        response.setDescription(product.getDescription());
        if (product.getProductImgs() != null) {
            response.setProductImgs(new ArrayList<>(product.getProductImgs()));
        }
        response.setCategories(product.getCategories().stream().map(category -> new ClientCategoryResponse(category.getName(), category.getSlug())).collect(Collectors.toSet()));
        response.setBrand(new ClientBrandResponse(product.getBrand().getName(), product.getBrand().getSlug()));
//        response.setCreatedAt(product.getCreatedAt());
//        response.setUpdatedAt(product.getUpdatedAt());
        return response;
    }


}
