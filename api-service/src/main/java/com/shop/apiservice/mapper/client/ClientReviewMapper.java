package com.shop.apiservice.mapper.client;

import com.shop.apiservice.dto.client.product.ClientReviewResponse;
import com.shop.shopcommon.entity.Review;
import org.springframework.stereotype.Component;

@Component
public class ClientReviewMapper {

    public ClientReviewResponse toClientReviewResponse(Review review) {
        ClientReviewResponse response = new ClientReviewResponse();
        response.setId(review.getId());
        response.setProductId(review.getProduct().getId());
        response.setUserId(review.getUser().getId());
        response.setRate(review.getRate());
        response.setContent(review.getContent());
        response.setReply(review.getReply());
        return response;
    }
}
