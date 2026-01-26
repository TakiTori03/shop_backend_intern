package com.shop.apiservice.mapper.client;

import com.shop.apiservice.dto.client.product.ClientProductDetailResponse;
import com.shop.apiservice.dto.client.product.ClientProductReponse;
import com.shop.shopcommon.entity.Product;
import com.shop.shopcommon.mapper.GlobalMapperConfiguration;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfiguration.class)
public interface ClientProductMapper {

    ClientProductReponse toListedResponse(Product product);

    ClientProductDetailResponse toDetailResponse(Product product);
}
