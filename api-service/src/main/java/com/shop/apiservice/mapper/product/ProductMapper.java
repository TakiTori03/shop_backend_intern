package com.shop.apiservice.mapper.product;


import com.shop.apiservice.dto.admin.product.ProductRequest;
import com.shop.apiservice.dto.admin.product.ProductResponse;
import com.shop.apiservice.mapper.GenericMapper;
import com.shop.shopcommon.entity.Product;
import com.shop.shopcommon.mapper.GlobalMapperConfiguration;
import org.mapstruct.Mapper;

@Mapper(config = GlobalMapperConfiguration.class, uses = {BrandMapper.class, CategoryMapper.class})
public interface ProductMapper extends GenericMapper<Product, ProductRequest, ProductResponse> {

}
