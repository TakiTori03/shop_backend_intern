package com.shop.apiservice.repository;

import com.shop.shopcommon.entity.Product;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    @EntityGraph(attributePaths = {"productImgs", "categories", "brand"})
    Optional<Product> findBySlugAndIsDeletedFalse(String slug);

    boolean existsBySku(String sku);

}
