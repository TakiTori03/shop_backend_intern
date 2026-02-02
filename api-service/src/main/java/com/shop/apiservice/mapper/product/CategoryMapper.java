package com.shop.apiservice.mapper.product;

import com.shop.apiservice.dto.admin.product.CategoryRequest;
import com.shop.apiservice.dto.admin.product.CategoryResponse;
import com.shop.apiservice.mapper.GenericMapper;
import com.shop.shopcommon.entity.Category;
import com.shop.shopcommon.mapper.GlobalMapperConfiguration;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfiguration.class)
public interface CategoryMapper extends GenericMapper<Category, CategoryRequest, CategoryResponse> {
}
