package com.shop.apiservice.repository;

import com.shop.shopcommon.entity.Brand;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface BrandRepository extends JpaRepository<Brand, Long>, JpaSpecificationExecutor<Brand> {
    @Query("SELECT COUNT(b.id) FROM Brand b")
    int countByBrandId();
}

