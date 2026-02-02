package com.shop.apiservice.repository;

import com.shop.shopcommon.entity.Product;
import com.shop.shopcommon.entity.Review;
import com.shop.shopcommon.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long>, JpaSpecificationExecutor<Review> {

    boolean existsByUserAndProduct(User user, Product product);

    @Query("select count(r) from Review r where r.product.id = :productId")
    long countReviewByProductId(Long productId);

    //chua ai danh gia thi cho 5* luon
    @Query("select coalesce(avg(r.rate), 5.0) from Review r where r.product.id = :productId")
    Double getAverageRateByProductId(Long productId);

    List<Review> findByProductId(Long productId);

    List<Review> findByUser(User user);

}
