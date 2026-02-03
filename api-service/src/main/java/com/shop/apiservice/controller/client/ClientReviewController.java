package com.shop.apiservice.controller.client;

import com.shop.apiservice.component.LocalizationUtil;
import com.shop.apiservice.dto.CollectionWrapper;
import com.shop.apiservice.dto.client.product.ClientReviewRequest;
import com.shop.apiservice.dto.client.product.ClientReviewResponse;
import com.shop.apiservice.service.ReviewService;
import com.shop.shopcommon.constant.MessageKeys;
import com.shop.shopcommon.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/client-api/v1/reviews")
@RequiredArgsConstructor
public class ClientReviewController {
    private final ReviewService reviewService;

    @PostMapping("/product/{productId}")
    public ResponseEntity<ApiResponse<?>> createReview(@Valid @RequestBody ClientReviewRequest request, @PathVariable Long productId) {
        ClientReviewResponse response = reviewService.createReview(request, productId);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<ClientReviewResponse>builder()
                        .success(true)
                        .message(LocalizationUtil.toLocale(MessageKeys.REVIEW_INSERT_SUCCESS))
                        .payload(response)
                        .build());
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<ApiResponse<?>> getAllReviewForProduct(@PathVariable Long productId) {
        List<ClientReviewResponse> response = reviewService.getAllReviewForProduct(productId);

        return ResponseEntity.ok(ApiResponse.<CollectionWrapper<ClientReviewResponse>>builder()
                .payload(CollectionWrapper.of(response))
                .message(LocalizationUtil.toLocale(MessageKeys.GET_ALL_REVIEW_SUCCESS))
                .build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updateReview(
            @PathVariable Long id,
            @Valid @RequestBody ClientReviewRequest request) {
        ClientReviewResponse response = reviewService.updateReview(id, request);
        return ResponseEntity.ok(ApiResponse.<ClientReviewResponse>builder()
                .success(true)
                .message(LocalizationUtil.toLocale(MessageKeys.UPDATE_REVIEW_SUCCESS))
                .payload(response)
                .build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> deleteReview(@PathVariable Long id) {
        reviewService.deleteReview(id);
        return ResponseEntity.ok(ApiResponse.builder().success(true)
                .message(LocalizationUtil.toLocale(MessageKeys.DELETE_REVIEW_SUCCESS)).build());
    }

    @GetMapping("/my-reviews")
    public ResponseEntity<ApiResponse<?>> getAllMyReview() {
        List<ClientReviewResponse> response = reviewService.getAllMyReview();
        return ResponseEntity.ok(ApiResponse.<CollectionWrapper<ClientReviewResponse>>builder()
                .success(true)
                .message(LocalizationUtil.toLocale(MessageKeys.GET_ALL_REVIEW_SUCCESS))
                .payload(CollectionWrapper.of(response))
                .build());
    }
}
