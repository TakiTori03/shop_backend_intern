package com.shop.apiservice.controller.admin;

import com.shop.apiservice.component.LocalizationUtil;
import com.shop.apiservice.dto.admin.user.UserRequest;
import com.shop.apiservice.dto.admin.user.UserResponse;
import com.shop.apiservice.service.UserService;
import com.shop.shopcommon.constant.AppConstants;
import com.shop.shopcommon.constant.MessageKeys;
import com.shop.shopcommon.dto.ApiResponse;
import com.shop.shopcommon.dto.ListResponse;
import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getAllUsers(
            @RequestParam(name = "page", defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(name = "size", defaultValue = AppConstants.DEFAULT_PAGE_SIZE) int size,
            @RequestParam(name = "filter", required = false) @Nullable String filter,
            @RequestParam(name = "sort", required = false) @Nullable String sort,
            @RequestParam(name = "search", required = false) @Nullable String search,
            @RequestParam(name = "status", required = false) Integer status,
            @RequestParam(name = "isDeleted", required = false) Boolean showDeleted) {

        Page<UserResponse> response = userService.getAllUsers(page, size, filter, sort, search, status, showDeleted);

        return ResponseEntity.ok(ApiResponse.<ListResponse<UserResponse>>builder()
                .success(true)
                .message(LocalizationUtil.toLocale(MessageKeys.GET_ALL_USER_SUCCESS))
                .payload(ListResponse.of(response.getContent(), response))
                .build());
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> createUser(@Validated(UserRequest.OnCreate.class) @RequestBody UserRequest request) {
        UserResponse user = userService.createUserByAdmin(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<UserResponse>builder()
                        .success(true)
                        .message(LocalizationUtil.toLocale(MessageKeys.CREATE_USER_SUCCESS))
                        .payload(user)
                        .build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> getUserDetail(@PathVariable Long id) {
        UserResponse user = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.<UserResponse>builder()
                .success(true)
                .message(LocalizationUtil.toLocale(MessageKeys.GET_INFORMATION_SUCCESS))
                .payload(user)
                .build());
    }

    @GetMapping("/reset-pass/{id}")
    public ResponseEntity<ApiResponse<?>> resetPasswordByAdmin(@PathVariable Long id) {
        userService.resetPasswordByAdmin(id);
        return ResponseEntity.ok(ApiResponse.<UserResponse>builder()
                .message(LocalizationUtil.toLocale(MessageKeys.RESET_PASSWORD_SUCCESS))
                .success(true)
                .build());
    }


    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updateUser(
            @PathVariable Long id,
            @Validated(UserRequest.OnUpdate.class) @RequestBody UserRequest request) {
        UserResponse response = userService.updateUser(id, request);
        return ResponseEntity.ok(ApiResponse.<UserResponse>builder()
                .success(true)
                .message(LocalizationUtil.toLocale(MessageKeys.UPDATE_USER_SUCCESS))
                .payload(response)
                .build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> softDeleteUser(@PathVariable Long id) {
        userService.softDeleteUser(id);
        return ResponseEntity.ok(ApiResponse.builder().success(true)
                .message(LocalizationUtil.toLocale(MessageKeys.DELETE_USER_SUCCESS)).build());
    }
}
