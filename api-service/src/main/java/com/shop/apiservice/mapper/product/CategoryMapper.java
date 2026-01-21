package com.shop.apiservice.mapper.product;

import com.shop.apiservice.dto.product.CategoryRequest;
import com.shop.apiservice.dto.product.CategoryResponse;
import com.shop.apiservice.mapper.GenericMapper;
import com.shop.shopcommon.entity.Category;
import com.shop.shopcommon.mapper.GlobalMapperConfiguration;
import com.shop.shopcommon.util.MapperUntil;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfiguration.class, uses = {MapperUntil.class})
public interface CategoryMapper extends GenericMapper<Category, CategoryRequest, CategoryResponse> {
}
