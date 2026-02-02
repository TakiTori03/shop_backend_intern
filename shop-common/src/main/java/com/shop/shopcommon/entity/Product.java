package com.shop.shopcommon.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.shop.shopcommon.entity.behavior.SoftDeletable;
import com.shop.shopcommon.entity.behavior.SoftDeleteEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Entity
@Table(name = "products", indexes = {
        @Index(name = "idx_product_slug", columnList = "slug"),
        @Index(name = "idx_product_sku", columnList = "sku"),
        @Index(name = "idx_product_status", columnList = "status")
})
public class Product extends SoftDeleteEntity implements SoftDeletable {

    @Column(name = "name", nullable = false, length = 350)
    private String name;

    @Column(name = "slug", nullable = false, unique = true)
    private String slug;

    @Column(name = "sku", nullable = false, unique = true, length = 100)
    private String sku;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal price;

    @Column(name = "thumbnail")
    private String thumbnail;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String description;

    // Ảnh phụ - Tách ra bảng riêng để dễ quản lý và load
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "product_images", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "image_url")
    private List<String> productImgs = new ArrayList<>();

    @Column(name = "product_stock", nullable = false)
    private Integer productStock = 0;

    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "product_category",
            joinColumns = @JoinColumn(name = "product_id"),
            inverseJoinColumns = @JoinColumn(name = "category_id")
    )
    private Set<Category> categories = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "brand_id")
    private Brand brand;

    @Column(name = "view_count")
    private Long viewCount = 0L;

    // trang thai san pham (0): chua nhap ve (1): san sang de ban (2): khong con ban
    @Column(name = "status", nullable = false, columnDefinition = "TINYINT")
    private Integer status;

    @JsonManagedReference
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Review> reviews = new ArrayList<>();

    @Override
    public void maskDeleted() {
        super.setDeleted(true);
        super.setDeletedAt(Instant.now());
    }
}

