package com.shop.workerservice.repository;

import com.shop.shopcommon.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    @Modifying
    @Query("UPDATE Product p SET p.viewCount = :view WHERE p.id = :productId")
    void updateViewCount(@Param("productId") Long productId, @Param("view") Long view);
}