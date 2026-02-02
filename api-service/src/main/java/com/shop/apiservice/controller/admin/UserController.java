package com.shop.apiservice.controller.admin;

import com.shop.apiservice.dto.admin.user.UserRequest;
import com.shop.apiservice.dto.admin.user.UserResponse;
import com.shop.apiservice.service.UserService;
import com.shop.shopcommon.constant.AppConstants;
import com.shop.shopcommon.dto.ApiResponse;
import com.shop.shopcommon.dto.ListResponse;
import jakarta.annotation.Nullable;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
                .payload(ListResponse.of(response.getContent(), response))
                .build());
    }

    @PostMapping
    public ResponseEntity<ApiResponse<?>> createUser(@RequestBody UserRequest request) {
        UserResponse user = userService.createUserByAdmin(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.<UserResponse>builder()
                        .success(true)
                        .payload(user)
                        .build());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> getUserDetail(@PathVariable Long id) {
        UserResponse user = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.<UserResponse>builder()
                .success(true)
                .payload(user)
                .build());
    }

    @GetMapping("/reset-pass/{id}")
    public ResponseEntity<ApiResponse<?>> resetPasswordByAdmin(@PathVariable Long id) {
        userService.resetPasswordByAdmin(id);
        return ResponseEntity.ok(ApiResponse.<UserResponse>builder()
                .success(true)
                .build());
    }


    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> updateUser(
            @PathVariable Long id,
            @RequestBody UserRequest request) {
        UserResponse response = userService.updateUser(id, request);
        return ResponseEntity.ok(ApiResponse.<UserResponse>builder()
                .success(true)
                .payload(response)
                .build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> softDeleteUser(@PathVariable Long id) {
        userService.softDeleteUser(id);
        return ResponseEntity.ok(ApiResponse.builder().success(true).build());
    }
}
