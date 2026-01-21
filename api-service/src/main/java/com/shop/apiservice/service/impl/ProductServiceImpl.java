package com.shop.apiservice.service.impl;

import com.shop.apiservice.dto.client.ClientProductDetailResponse;
import com.shop.apiservice.dto.client.ClientProductReponse;
import com.shop.apiservice.integration.redis.RedisService;
import com.shop.apiservice.mapper.client.ClientProductMapper;
import com.shop.apiservice.repository.ProductRepository;
import com.shop.apiservice.repository.specification.ProductSpecs;
import com.shop.apiservice.service.ProductService;
import com.shop.shopcommon.constant.FieldName;
import com.shop.shopcommon.constant.ResourceName;
import com.shop.shopcommon.entity.Product;
import com.shop.shopcommon.exception.payload.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;


@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ClientProductMapper clientProductMapper;
    private final RedisService redisService;

    @Override
    public Page<ClientProductReponse> getAllProducts(int page, int size, String filter, String sortKey, String search, boolean saleable, boolean newable) {

        Sort sort = switch (Optional.ofNullable(sortKey).orElse("")) {
            case "lowest-price" -> Sort.by(Sort.Direction.ASC, "price");
            case "highest-price" -> Sort.by(Sort.Direction.DESC, "price");
            default -> newable ? Sort.by(Sort.Direction.DESC, "createdAt")
                    : Sort.by(Sort.Direction.DESC, "id");
        };

        Pageable pageable = "random".equals(sortKey)
                ? PageRequest.of(page - 1, size)
                : PageRequest.of(page - 1, size, sort);

        Specification<Product> spec = ProductSpecs.build(filter, search, saleable, sortKey);
        Page<Product> productPage = productRepository.findAll(spec, pageable);

        return productPage.map(clientProductMapper::toListedResponse);
    }

    @Override
    public ClientProductDetailResponse getProductBySlug(String slug) {

        Product product = productRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException(ResourceName.PRODUCT, FieldName.SLUG, slug));

        redisService.incrementViewCount(product.getSku());

        return clientProductMapper.toDetailResponse(product);
    }
}
