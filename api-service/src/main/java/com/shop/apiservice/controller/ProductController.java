package com.shop.apiservice.controller;

import com.shop.shopcommon.dto.ApiResponse;
import com.shop.shopcommon.constant.AppConstants;
import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
@Slf4j
public class ProductController {


//    @GetMapping
//    public ResponseEntity<ApiResponse<?>> getAllProducts(
//            @RequestParam(name = "page", defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
//            @RequestParam(name = "size", defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
//            @RequestParam(name = "filter", required = false) @Nullable String filter,
//            @RequestParam(name = "sort", required = false, defaultValue = AppConstants.DEFAULT_SORT) @Nullable String sort,
//            @RequestParam(name = "search", required = false) @Nullable String search,
//            @RequestParam(name = "saleable", required = false) boolean saleable,
//            @RequestParam(name = "newable", required = false) boolean newable) {
//
//
//    }

}
