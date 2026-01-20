package com.shop.apiservice.entity;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "products" ,indexes = {
@Index(name = "idx_product_slug", columnList = "slug"),
@Index(name = "idx_product_category", columnList = "category"),
@Index(name = "idx_product_status", columnList = "status")
})
public class Product extends BaseEntity{

    @Column(name = "name", nullable = false, length = 350)
    private String name;

    @Column(name = "slug", nullable = false, unique = true)
    private String slug;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(name = "thumbnail")
    private String thumbnail;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String description;

    // Ảnh phụ - Tách ra bảng riêng để dễ quản lý và load
    @ElementCollection
    @CollectionTable(name = "product_images", joinColumns = @JoinColumn(name = "product_id"))
    @Column(name = "image_url")
    private List<String> productImgs = new ArrayList<>();

    @Column(name = "product_stock", nullable = false)
    private Integer productStock = 0;

    @Column(name = "category")
    private String category;

    @Column(name = "brand")
    private String brand;

    @Column(name = "view_count")
    private Long viewCount = 0L;

    private Integer status;

    @JsonManagedReference
    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Comment> comments = new ArrayList<>();
}

