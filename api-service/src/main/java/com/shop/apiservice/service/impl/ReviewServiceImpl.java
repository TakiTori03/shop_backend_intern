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

        log.info("Starting to create review for product ID: {}", productId);

        User user = userService.getUserWithAuthorities()
                .orElseThrow(() -> {
                    log.warn("Create review failed: User is unauthenticated");
                    return new AppException(ErrorCode.UNAUTHENTICATED);
                });
        Product product = productRepository.findById(productId)
                .orElseThrow(() ->
                {
                    log.error("Create review failed: Product ID {} not found", productId);
                    return new ResourceNotFoundException(ResourceName.PRODUCT, FieldName.ID, productId);
                });

        if (reviewRepository.existsByUserAndProduct(user, product)) {
            log.warn("User ID: {} already reviewed Product ID: {}", user.getId(), productId);
            throw new AppException(ErrorCode.REVIEW_NOT_ALLOWED);
        }

        Review newReview = new Review();
        newReview.setUser(user);
        newReview.setProduct(product);

        newReview.setRate(request.getRate());
        newReview.setContent(request.getContent());

        Review savedReview = reviewRepository.save(newReview);
        log.info("Review created successfully. Review ID: {} | User ID: {} | Product ID: {}",
                savedReview.getId(), user.getId(), productId);

        return clientReviewMapper.toClientReviewResponse(savedReview);
    }

    @Override
    public List<ClientReviewResponse> getAllReviewForProduct(Long productId) {
        log.debug("Fetching all reviews for product ID: {}", productId);
        List<Review> reviews = reviewRepository.findByProductId(productId);

        log.info("Found {} reviews for product ID: {}", reviews.size(), productId);
        return reviews.stream().map(clientReviewMapper::toClientReviewResponse).toList();
    }

    @Override
    @Transactional
    public ClientReviewResponse updateReview(Long id, ClientReviewRequest request) {
        log.info("Updating review ID: {}", id);

        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Update failed: Review ID {} not found", id);
                    return new ResourceNotFoundException(ResourceName.REVIEW, FieldName.ID, id);
                });

        Optional.ofNullable(request.getRate()).ifPresent(review::setRate);
        Optional.ofNullable(request.getContent()).ifPresent(review::setContent);

        reviewRepository.save(review);
        log.info("Review ID: {} updated successfully by User ID: {}", id, review.getUser().getId());

        return clientReviewMapper.toClientReviewResponse(review);
    }

    @Override
    @Transactional
    public void deleteReview(Long id) {
        log.info("Request to delete review ID: {}", id);
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ResourceName.REVIEW, FieldName.ID, id));

        User user = userService.getUserWithAuthorities()
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHENTICATED));

        if (!review.getUser().equals(user)) {
            log.warn("Security Alert: User ID {} attempted to delete Review ID {} owned by User ID {}",
                    user.getId(), id, review.getUser().getId());
            throw new AppException(ErrorCode.REVIEW_NOT_ALLOWED);
        }

        reviewRepository.delete(review);
        log.info("Review ID: {} deleted successfully by owner ID: {}", id, user.getId());
    }

    @Override
    public List<ClientReviewResponse> getAllMyReview() {
        User user = userService.getUserWithAuthorities()
                .orElseThrow(() -> new AppException(ErrorCode.UNAUTHENTICATED));
        log.debug("Fetching all reviews for user ID: {}", user.getId());
        return reviewRepository.findByUser(user).stream().map(clientReviewMapper::toClientReviewResponse).toList();
    }
}
