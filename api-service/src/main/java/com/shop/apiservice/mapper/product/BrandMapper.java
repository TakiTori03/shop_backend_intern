package com.shop.apiservice.mapper.product;

import com.shop.apiservice.dto.admin.product.BrandRequest;
import com.shop.apiservice.dto.admin.product.BrandResponse;
import com.shop.apiservice.mapper.GenericMapper;
import com.shop.shopcommon.entity.Brand;
import com.shop.shopcommon.mapper.GlobalMapperConfiguration;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfiguration.class)
public interface BrandMapper extends GenericMapper<Brand, BrandRequest, BrandResponse> {
}
