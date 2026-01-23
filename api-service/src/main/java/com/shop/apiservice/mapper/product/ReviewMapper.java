package com.shop.apiservice.mapper.product;

import com.shop.apiservice.component.MapperEntityResolver;
import com.shop.apiservice.dto.product.ReviewRequest;
import com.shop.apiservice.dto.product.ReviewResponse;
import com.shop.apiservice.mapper.GenericMapper;
import com.shop.shopcommon.entity.Review;
import com.shop.shopcommon.mapper.GlobalMapperConfiguration;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = GlobalMapperConfiguration.class, uses = MapperEntityResolver.class)
public interface ReviewMapper extends GenericMapper<Review, ReviewRequest, ReviewResponse> {

    @Override
    @Mapping(target = "content", ignore = true)
    @Mapping(target = "rate", ignore = true)
    Review partialUpdate(Review entity, ReviewRequest request);


}
