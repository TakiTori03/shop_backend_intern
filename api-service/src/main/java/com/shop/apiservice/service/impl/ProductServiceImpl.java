package com.shop.apiservice.service.impl;

import com.shop.apiservice.dto.admin.product.ProductRequest;
import com.shop.apiservice.dto.admin.product.ProductResponse;
import com.shop.apiservice.dto.client.product.ClientProductDetailResponse;
import com.shop.apiservice.dto.client.product.ClientProductResponse;
import com.shop.apiservice.integration.redis.RedisService;
import com.shop.apiservice.mapper.client.ClientProductMapper;
import com.shop.apiservice.mapper.product.ProductMapper;
import com.shop.apiservice.repository.BrandRepository;
import com.shop.apiservice.repository.CategoryRepository;
import com.shop.apiservice.repository.ProductRepository;
import com.shop.apiservice.repository.ReviewRepository;
import com.shop.apiservice.repository.specification.ProductSpecs;
import com.shop.apiservice.service.ProductService;
import com.shop.shopcommon.constant.*;
import com.shop.shopcommon.dto.event.ProductChangedEvent;
import com.shop.shopcommon.dto.search.ProductSearchDTO;
import com.shop.shopcommon.entity.Brand;
import com.shop.shopcommon.entity.Category;
import com.shop.shopcommon.entity.Product;
import com.shop.shopcommon.exception.AppException;
import com.shop.shopcommon.exception.ErrorCode;
import com.shop.shopcommon.exception.payload.InvalidParamException;
import com.shop.shopcommon.exception.payload.ResourceNotFoundException;
import com.shop.shopcommon.util.SortUtil;
import com.shop.shopcommon.util.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;


@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ClientProductMapper clientProductMapper;
    private final ProductMapper productMapper;
    private final RedisService redisService;
    private final BrandRepository brandRepository;
    private final CategoryRepository categoryRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final ReviewRepository reviewRepository;

    //danh cho client
    @Override
    public Page<ClientProductResponse> getAllProducts(int page, int size, String filter, String sort, String search, Boolean saleable, Boolean newable) {

        // 1. Kiểm tra xem đây có phải là yêu cầu Mặc định (Trang chủ) không
        boolean isDefaultAll = (page == Integer.parseInt(AppConstants.DEFAULT_PAGE_NUMBER)) &&
                (size == Integer.parseInt(AppConstants.DEFAULT_PAGE_SIZE)) &&
                (sort == null && filter == null && search == null && saleable == null && newable == null);

        // 2. Nếu là Mặc định -> Thử lấy từ Cache trước
        if (isDefaultAll) {
            Page<ClientProductResponse> cached = redisService.getCachedProductList();
            if (cached != null) {
                log.info("Get all products - Cache HIT for default page");
                return cached;
            }
            log.info("Get all products - Cache MISS for default page. Querying database...");
        }

        // 3. Logic truy vấn Database (Dùng chung cho cả 2 trường hợp Cache Miss hoặc Not Default)
        Pageable pageable = (sort == null)
                ? PageRequest.of(page - 1, size)
                : PageRequest.of(page - 1, size, SortUtil.parse(sort));

        Specification<Product> spec = ProductSpecs.buildClientSpec(filter, search, saleable, newable);
        Page<Product> productPage = productRepository.findAll(spec, pageable);

        log.debug("Found {} products from database for page {}", productPage.getNumberOfElements(), page);

        Page<ClientProductResponse> response = productPage.map(clientProductMapper::toListedResponse);

        // 4. Nếu là Mặc định và vừa query DB xong -> Nạp vào Cache cho lần sau
        if (isDefaultAll) {
            redisService.saveProductList(response);
            log.info("Cached default product list success");
        }

        return response;
    }

    @Override
    public ClientProductDetailResponse getProductDetail(Long id) {
        log.info("Getting product detail for id: {}", id);
        //tim trong cache
        ClientProductDetailResponse cached = redisService.getCachedProduct(id);
        //cache hit
        if (cached != null) {
//            if ("NULL".equals(cached)) {
//                throw new ResourceNotFoundException(ResourceName.PRODUCT, FieldName.SLUG, slug);
//            }
            log.info("Cache HIT for product detail id: {}", id);
            redisService.incrementViewCount(id);
            cached.setViewCount(redisService.getViewCount(id));
            return cached;
        }

        log.info("Cache MISS for product detail id: {}. Fetching from DB", id);
        //cache miss
        Product product = productRepository.findByIdAndIsDeletedFalse(id)
                .orElseGet(() -> {
//                    redisService.saveProductDetail(slug, "NULL");
                    log.warn("Product not found with id: {}", id);
                    throw new ResourceNotFoundException(ResourceName.PRODUCT, FieldName.ID, id);
                });


        ClientProductDetailResponse clientProductDetailResponse = clientProductMapper.toDetailResponse(product);
        //update view count redis
        redisService.setViewCount(product.getId(), product.getViewCount());
        redisService.incrementViewCount(product.getId());

        log.debug("Updated view count for id: {} via Redis", id);

        clientProductDetailResponse.setViewCount(redisService.getViewCount(id));
        clientProductDetailResponse.setAverageRate(reviewRepository.getAverageRateByProductId(product.getId()));
        clientProductDetailResponse.setTotalReviews(reviewRepository.countReviewByProductId(product.getId()));

        //nap lai cache
        redisService.saveProductDetail(id, clientProductDetailResponse);
        return clientProductDetailResponse;
    }


    //danh cho admin
    @Override
    public Page<ProductResponse> getAllProductsForAdmin(int page, int size, String filter, String sort, String search, Integer status, Boolean showDeleted) {
        Pageable pageable = (sort == null) ? PageRequest.of(page - 1, size) : PageRequest.of(page - 1, size, SortUtil.parse(sort));
        Specification<Product> spec = ProductSpecs.buildAdminSpec(filter, search, status, showDeleted);
        Page<Product> productPage = productRepository.findAll(spec, pageable);

        return productPage.map(productMapper::entityToResponse);
    }

    @Override
    public ProductResponse getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ResourceName.PRODUCT, FieldName.ID, id));
        return productMapper.entityToResponse(product);
    }


    //tao san pham moi & viewcount = 0 (chu y sau khi tao sku & slug product la constant)
    @Override
    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        log.info("Starting to create new product with SKU: {}", request.getSku());
        //kiem tra unique sku
        if (productRepository.existsBySku(request.getSku())) {
            log.warn("Create product failed: SKU {} already exists", request.getSku());
            throw new InvalidParamException(MessageKeys.PRODUCT_SKU_EXIST);
        }

        Product product = productMapper.requestToEntity(request);

        Brand brand = brandRepository.findById(request.getBrandId())
                .orElseThrow(() -> new ResourceNotFoundException(ResourceName.BRAND, FieldName.ID, request.getBrandId()));
        product.setBrand(brand);

        Set<Category> categories = new HashSet<>(categoryRepository.findAllById(request.getCategoryIds()));

        if (categories.isEmpty()) {
            throw new ResourceNotFoundException(ResourceName.CATEGORY, FieldName.ID, request.getCategoryIds());
        }
        product.setCategories(categories);
        product.setProductImgs(request.getProductImgs());
        String baseSlug = StringUtil.toSlug(request.getName());
        product.setSlug(baseSlug + "-" + request.getSku().toLowerCase());

        //thiet lap cac gia tri mac dinh
        product.setViewCount(0L);

        Product savedProduct = productRepository.save(product);
        log.info("Product created successfully with ID: {} and Slug: {}", savedProduct.getId(), savedProduct.getSlug());

        //cache eviction
        redisService.clearProductRelatedCache(savedProduct.getId());
        log.debug("Evicted cache for slug: {}", savedProduct.getSlug());

        //ban su kien len eventBridge
        eventPublisher.publishEvent(ProductChangedEvent.of(EntityActionType.CREATED, new ProductSearchDTO(savedProduct)));
        log.info("Published ProductChangedEvent (CREATED) for Product ID: {}", savedProduct.getId());

        return productMapper.entityToResponse(savedProduct);
    }

    //cap nhat product ( chi cap nhat tung phan (neu co) & khong bao gio cap nhat lai slug & sku
    @Override
    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {

        log.info("Updating product ID: {}", id);

        // 1. Tìm sản phẩm hiện tại
        Product product = productRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Update failed: Product ID {} not found", id);
                    return new ResourceNotFoundException(ResourceName.PRODUCT, FieldName.ID, id);
                });


        Optional.ofNullable(request.getPrice()).ifPresent(product::setPrice);
        Optional.ofNullable(request.getProductStock()).ifPresent(product::setProductStock);
        Optional.ofNullable(request.getThumbnail()).ifPresent(product::setThumbnail);
        Optional.ofNullable(request.getDescription()).ifPresent(product::setDescription);
        Optional.ofNullable(request.getStatus()).ifPresent(product::setStatus);

        Optional.ofNullable(request.getName()).ifPresent(product::setName);


        Optional.ofNullable(request.getBrandId()).ifPresent(brandId -> {
            if (!brandId.equals(product.getBrand().getId())) {
                Brand brand = brandRepository.findById(brandId)
                        .orElseThrow(() -> new ResourceNotFoundException(ResourceName.BRAND, FieldName.ID, brandId));
                product.setBrand(brand);
            }
        });


        Optional.ofNullable(request.getCategoryIds()).ifPresent(categoryIds -> {
            if (!categoryIds.isEmpty()) {
                Set<Category> categories = new HashSet<>(categoryRepository.findAllById(categoryIds));
                if (categories.size() != categoryIds.size()) {
                    throw new ResourceNotFoundException(ResourceName.CATEGORY, FieldName.ID, categoryIds);
                }
                product.setCategories(categories);
            }
        });

        // 6. Lưu thay đổi
        Product savedProduct = productRepository.save(product);
        log.info("Product ID: {} updated successfully", id);

        // 7. Xóa Cache (Eviction)
        redisService.clearProductRelatedCache(product.getId());

        //ban su kien len eventBridge
        eventPublisher.publishEvent(ProductChangedEvent.of(EntityActionType.UPDATED, new ProductSearchDTO(savedProduct)));
        return productMapper.entityToResponse(savedProduct);
    }

    @Override
    public void softDeleteProduct(Long id) {
        log.info("Soft deleting product ID: {}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ResourceName.PRODUCT, FieldName.ID, id));

        if (product.isDeleted()) {
            throw new AppException(ErrorCode.PRODUCT_ALREADY_DELETED);
        }
        
        product.maskDeleted();
        productRepository.save(product);
        log.info("Product ID: {} marked as deleted (Soft Delete)", id);

        //xoa cache
        redisService.clearProductRelatedCache(product.getId());

        //ban su kien len eventBridge
        eventPublisher.publishEvent(ProductChangedEvent.of(EntityActionType.DELETED, new ProductSearchDTO(product)));
    }
}
