package com.shop.apiservice.service.seeder;


import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shop.apiservice.dto.product.ProductManualDTO;
import com.shop.apiservice.repository.BrandRepository;
import com.shop.apiservice.repository.CategoryRepository;
import com.shop.apiservice.repository.ProductRepository;
import com.shop.shopcommon.constant.EntityActionType;
import com.shop.shopcommon.dto.event.ProductChangedEvent;
import com.shop.shopcommon.dto.search.ProductSearchDTO;
import com.shop.shopcommon.entity.Brand;
import com.shop.shopcommon.entity.Category;
import com.shop.shopcommon.entity.Product;
import com.shop.shopcommon.util.StringUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Profile("dev")
public class ProductDataSeeder {
    private final ProductRepository productRepository;
    private final BrandRepository brandRepository;
    private final CategoryRepository categoryRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final ObjectMapper objectMapper;

    @Transactional
    public void seed() {
        try {
            // 1. Đọc dữ liệu từ resource
            InputStream is = getClass().getResourceAsStream("/db/seeder/products-seed.json");
            List<ProductManualDTO> dtos = objectMapper.readValue(is, new TypeReference<List<ProductManualDTO>>() {
            });

            for (ProductManualDTO dto : dtos) {
                // 2. Kiểm tra Unique SKU (Chống Duplicate)
                if (productRepository.existsBySku(dto.getSku())) {
                    continue;
                }

                // 3. Quy đổi String Name -> Database Entity
                // Tìm Brand theo tên
                Brand brand = brandRepository.findByName(dto.getBrandName()).orElse(null);

                if (brand == null) {
                    continue;
                }

                // Tìm tập hợp Category theo danh sách tên
                Set<Category> categories = categoryRepository.findAllByNameIn(dto.getCategoryNames());

                // 3. Kiểm tra nếu không tìm thấy bất kỳ category nào hoặc số lượng không khớp (tùy bạn quyết định)
                if (categories.isEmpty()) {
                    continue;
                }

                // 4. Map dữ liệu vào Entity Product (Khớp Schema của bạn)
                Product product = new Product();
                product.setName(dto.getName());
                product.setSku(dto.getSku());
                product.setPrice(dto.getPrice());
                product.setThumbnail(dto.getThumbnail());
                product.setDescription(dto.getDescription());
                product.setProductImgs(dto.getProductImgs()); // Lưu vào bảng product_images
                product.setProductStock(dto.getProductStock());
                product.setStatus(dto.getStatus());
                product.setViewCount(0L);


                product.setBrand(brand);
                product.setCategories(categories);

                // 5. Tạo Slug (Y hệt hàm createProduct của bạn)
                String baseSlug = StringUtil.toSlug(dto.getName());
                product.setSlug(baseSlug + "-" + dto.getSku().toLowerCase());

                // 6. Lưu Database & Đồng bộ hạ tầng
                Product savedProduct = productRepository.save(product);


                // 7. BẮN EVENT KAFKA (Dùng ProductSearchDTO đã có sẵn trong dự án)
                eventPublisher.publishEvent(ProductChangedEvent.of(
                        EntityActionType.CREATED,
                        new ProductSearchDTO(savedProduct)
                ));


            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}