package com.shop.apiservice.service.impl;

import com.shop.apiservice.dto.client.product.ClientReviewRequest;
import com.shop.apiservice.dto.client.product.ClientReviewResponse;
import com.shop.apiservice.mapper.client.ClientReviewMapper;
import com.shop.apiservice.mapper.product.ReviewMapper;
import com.shop.apiservice.repository.ProductRepository;
import com.shop.apiservice.repository.ReviewRepository;
import com.shop.apiservice.service.ReviewService;
import com.shop.shopcommon.constant.FieldName;
import com.shop.shopcommon.constant.ResourceName;
import com.shop.shopcommon.entity.Product;
import com.shop.shopcommon.entity.Review;
import com.shop.shopcommon.entity.User;
import com.shop.shopcommon.exception.AppException;
import com.shop.shopcommon.exception.ErrorCode;
import com.shop.shopcommon.exception.payload.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ReviewServiceImpl implements ReviewService {

    private final UserServiceImpl userService;

    private final ProductRepository productRepository;
    private final ReviewRepository reviewRepository;

    private final ClientReviewMapper clientReviewMapper;
    private final ReviewMapper reviewMapper;

    @Override
    @Transactional
    public ClientReviewResponse createReview(ClientReviewRequest request, Long productId) {
        User user = userService.getUserWithAuthorities()
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHENTICATED));
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException(ResourceName.PRODUCT, FieldName.ID, productId));

        if (reviewRepository.existsByUserAndProduct(user, product)) {
            throw new AppException(ErrorCode.REVIEW_NOT_ALLOWED);
        }

        Review newReview = new Review();
        newReview.setUser(user);
        newReview.setProduct(product);

        newReview.setRate(request.getRate());
        newReview.setContent(request.getContent());

        Review savedReview = reviewRepository.save(newReview);
        log.debug("Review with id: {} has been created", newReview.getId());

        return clientReviewMapper.toClientReviewResponse(savedReview);
    }

    @Override
    public List<ClientReviewResponse> getAllReviewForProduct(Long productId) {
        return reviewRepository.findByProductId(productId).stream().map(clientReviewMapper::toClientReviewResponse).toList();
    }

    @Override
    @Transactional
    public ClientReviewResponse updateReview(Long id, ClientReviewRequest request) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ResourceName.REVIEW, FieldName.ID, id));

        Optional.ofNullable(request.getRate()).ifPresent(review::setRate);
        Optional.ofNullable(request.getContent()).ifPresent(review::setContent);

        reviewRepository.save(review);
        log.debug("Review with id: {} has been updated", review.getId());

        return clientReviewMapper.toClientReviewResponse(review);
    }

    @Override
    @Transactional
    public void deleteReview(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ResourceName.REVIEW, FieldName.ID, id));

        User user = userService.getUserWithAuthorities()
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHENTICATED));

        if (!review.getUser().equals(user)) {
            throw new AppException(ErrorCode.REVIEW_NOT_ALLOWED);
        }

        reviewRepository.delete(review);
        log.debug("Review with id: {} has been deleted", review.getId());
    }

    @Override
    public List<ClientReviewResponse> getAllMyReview() {
        User user = userService.getUserWithAuthorities()
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHENTICATED));

        return reviewRepository.findByUser(user).stream().map(clientReviewMapper::toClientReviewResponse).toList();
    }
}
