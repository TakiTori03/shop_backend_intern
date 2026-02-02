package com.shop.apiservice.mapper.product;

import com.shop.apiservice.component.MapperEntityResolver;
import com.shop.apiservice.dto.admin.product.ReviewRequest;
import com.shop.apiservice.dto.admin.product.ReviewResponse;
import com.shop.apiservice.mapper.GenericMapper;
import com.shop.shopcommon.entity.Review;
import com.shop.shopcommon.mapper.GlobalMapperConfiguration;
import org.mapstruct.*;

@Mapper(config = GlobalMapperConfiguration.class, uses = MapperEntityResolver.class)
public interface ReviewMapper extends GenericMapper<Review, ReviewRequest, ReviewResponse> {

    //truoc khi mapping sang entity => kiem tra userID & productId co ton tai khong
    @BeforeMapping
    default void validateExistence(ReviewRequest request, @Context MapperEntityResolver resolver) {
        if (request.getProductId() != null) {
            resolver.checkProduct(request.getProductId());
        }
        if (request.getUserId() != null) {
            resolver.checkUser(request.getUserId());
        }
    }

    //cap nhat review cho admin ~ content, rate, reply review cho user(khong cho phep sua doi userId + productId)
    @Override
    @Mapping(target = "product", ignore = true)
    @Mapping(target = "user", ignore = true)
    Review partialUpdate(@MappingTarget Review entity, ReviewRequest request);


    //tao review moi, khong cho phep reply
    @Override
    @Mapping(target = "product", source = "productId", qualifiedByName = "resolveProduct")
    @Mapping(target = "user", source = "userId", qualifiedByName = "resolveUser")
    @Mapping(target = "reply", source = "reply", ignore = true)
    Review requestToEntity(ReviewRequest request);


    @Override
    @Mapping(target = "productId", source = "product.id")
    @Mapping(target = "userId", source = "user.id")
    ReviewResponse entityToResponse(Review entity);


}
