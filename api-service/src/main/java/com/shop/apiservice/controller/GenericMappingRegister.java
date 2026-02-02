package com.shop.apiservice.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.shop.apiservice.dto.admin.product.*;
import com.shop.apiservice.mapper.product.BrandMapper;
import com.shop.apiservice.mapper.product.CategoryMapper;
import com.shop.apiservice.mapper.product.ReviewMapper;
import com.shop.apiservice.repository.BrandRepository;
import com.shop.apiservice.repository.CategoryRepository;
import com.shop.apiservice.repository.ReviewRepository;
import com.shop.apiservice.service.common.CrudService;
import com.shop.apiservice.service.common.GenericService;
import com.shop.shopcommon.constant.AppConstants;
import com.shop.shopcommon.constant.ResourceName;
import com.shop.shopcommon.constant.SearchFields;
import com.shop.shopcommon.entity.Brand;
import com.shop.shopcommon.entity.Category;
import com.shop.shopcommon.entity.Review;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;
import org.springframework.web.util.pattern.PathPatternParser;

import java.util.List;

@Component
public class GenericMappingRegister {
    private final ApplicationContext context;
    private final RequestMappingHandlerMapping handlerMapping;
    //controllers
    private GenericController<BrandRequest, BrandResponse> brandController;
    private GenericController<CategoryRequest, CategoryResponse> categoryController;
    private GenericController<ReviewRequest, ReviewResponse> reviewController;
    //services
    private GenericService<Category, CategoryRequest, CategoryResponse> categoryService;
    private GenericService<Brand, BrandRequest, BrandResponse> brandService;
    private GenericService<Review, ReviewRequest, ReviewResponse> reviewService;

    public GenericMappingRegister(
            ApplicationContext context,
            @Qualifier("requestMappingHandlerMapping") RequestMappingHandlerMapping handlerMapping,
            GenericController<BrandRequest, BrandResponse> brandController,
            GenericController<CategoryRequest, CategoryResponse> categoryController,
            GenericController<ReviewRequest, ReviewResponse> reviewController,
            GenericService<Category, CategoryRequest, CategoryResponse> categoryService,
            GenericService<Brand, BrandRequest, BrandResponse> brandService,
            GenericService<Review, ReviewRequest, ReviewResponse> reviewService) {
        this.context = context;
        this.handlerMapping = handlerMapping;
        this.brandController = brandController;
        this.categoryController = categoryController;
        this.reviewController = reviewController;
        this.categoryService = categoryService;
        this.brandService = brandService;
        this.reviewService = reviewService;
    }

    // ham tao api
    private <I, O> void register(String resource,
                                 GenericController<I, O> controller,
                                 CrudService<Long, I, O> service,
                                 Class<I> requestType) throws NoSuchMethodException {
        RequestMappingInfo.BuilderConfiguration options = new RequestMappingInfo.BuilderConfiguration();
        options.setPatternParser(new PathPatternParser());

        controller.setCrudService(service);
        controller.setRequestType(requestType);

        handlerMapping.registerMapping(
                RequestMappingInfo.paths(AppConstants.BACKEND_PREFIX + resource)
                        .methods(RequestMethod.GET)
                        .produces(MediaType.APPLICATION_JSON_VALUE)
                        .options(options)
                        .build(),
                controller,
                controller.getClass().getMethod("getAllResources", int.class, int.class,
                        String.class, String.class, String.class, boolean.class));

        handlerMapping.registerMapping(
                RequestMappingInfo.paths(AppConstants.BACKEND_PREFIX + resource + "/{id}")
                        .methods(RequestMethod.GET)
                        .produces(MediaType.APPLICATION_JSON_VALUE)
                        .options(options)
                        .build(),
                controller,
                controller.getClass().getMethod("getResource", Long.class));

        handlerMapping.registerMapping(
                RequestMappingInfo.paths(AppConstants.BACKEND_PREFIX + resource)
                        .methods(RequestMethod.POST)
                        .consumes(MediaType.APPLICATION_JSON_VALUE)
                        .produces(MediaType.APPLICATION_JSON_VALUE)
                        .options(options)
                        .build(),
                controller,
                controller.getClass().getMethod("createResource", JsonNode.class));

        handlerMapping.registerMapping(
                RequestMappingInfo.paths(AppConstants.BACKEND_PREFIX + resource + "/{id}")
                        .methods(RequestMethod.PUT)
                        .consumes(MediaType.APPLICATION_JSON_VALUE)
                        .produces(MediaType.APPLICATION_JSON_VALUE)
                        .options(options)
                        .build(),
                controller,
                controller.getClass().getMethod("updateResource", Long.class, JsonNode.class));

        handlerMapping.registerMapping(
                RequestMappingInfo.paths(AppConstants.BACKEND_PREFIX + resource + "/{id}")
                        .methods(RequestMethod.DELETE)
                        .options(options)
                        .build(),
                controller,
                controller.getClass().getMethod("deleteResource", Long.class));

        handlerMapping.registerMapping(
                RequestMappingInfo.paths(AppConstants.BACKEND_PREFIX + resource)
                        .methods(RequestMethod.DELETE)
                        .consumes(MediaType.APPLICATION_JSON_VALUE)
                        .options(options)
                        .build(),
                controller,
                controller.getClass().getMethod("deleteResources", List.class));
    }

    @PostConstruct
    public void registerControllers() throws NoSuchMethodException {
        register("/categories", categoryController, categoryService.init(
                context.getBean(CategoryRepository.class),
                context.getBean(CategoryMapper.class),
                SearchFields.CATEGORY,
                ResourceName.CATEGORY), CategoryRequest.class);

        register("/brands", brandController, brandService.init(
                context.getBean(BrandRepository.class),
                context.getBean(BrandMapper.class),
                SearchFields.BRAND,
                ResourceName.BRAND), BrandRequest.class);

        register("/reviews", reviewController, reviewService.init(
                context.getBean(ReviewRepository.class),
                context.getBean(ReviewMapper.class),
                SearchFields.REVIEW,
                ResourceName.REVIEW), ReviewRequest.class);
    }
}
