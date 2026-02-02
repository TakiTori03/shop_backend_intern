package com.shop.apiservice.service;

import com.shop.apiservice.dto.client.product.ClientReviewRequest;
import com.shop.apiservice.dto.client.product.ClientReviewResponse;

import java.util.List;

public interface ReviewService {

    ClientReviewResponse createReview(ClientReviewRequest request, Long productId);

    List<ClientReviewResponse> getAllReviewForProduct(Long productId);

    ClientReviewResponse updateReview(Long id, ClientReviewRequest request);

    void deleteReview(Long id);

    List<ClientReviewResponse> getAllMyReview();
}
