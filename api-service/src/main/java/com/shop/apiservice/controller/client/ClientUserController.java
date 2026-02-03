package com.shop.apiservice.controller.client;

import com.shop.apiservice.component.LocalizationUtil;
import com.shop.apiservice.dto.auth.UserInfoDTO;
import com.shop.apiservice.dto.client.user.PasswordChangeRequest;
import com.shop.apiservice.dto.client.user.ProfileChangeRequest;
import com.shop.apiservice.service.UserService;
import com.shop.shopcommon.constant.MessageKeys;
import com.shop.shopcommon.dto.ApiResponse;
import com.shop.shopcommon.entity.User;
import com.shop.shopcommon.exception.AppException;
import com.shop.shopcommon.exception.ErrorCode;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/client-api/v1/users")
@RequiredArgsConstructor
public class ClientUserController {
    private final UserService userService;

    @GetMapping("/info")
    public ResponseEntity<ApiResponse<?>> getUserInfo() {

        UserInfoDTO userResponse = userService
                .getUserWithAuthorities()
                .map(UserInfoDTO::new)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message(LocalizationUtil.toLocale(MessageKeys.GET_INFORMATION_SUCCESS))
                .payload(userResponse)
                .build());
    }

    @PutMapping("/profile")
    public ResponseEntity<ApiResponse<?>> updateProfile(@Valid @RequestBody ProfileChangeRequest request) {
        User response = userService.updateProfile(request.getName(), request.getGender(), request.getPhoneNumber(), request.getAddress(), request.getAvatar(), request.getDateOfBirth());
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message(LocalizationUtil.toLocale(MessageKeys.UPDATE_USER_SUCCESS))
                .payload(new UserInfoDTO(response))
                .build());
    }

    @PutMapping("/change-password")
    public ResponseEntity<ApiResponse<?>> changePassword(@Valid @RequestBody PasswordChangeRequest request) {
        userService.changePassword(request.getCurrentPassword(), request.getNewPassword());
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message(LocalizationUtil.toLocale(MessageKeys.CHANGE_PASSWORD_SUCCESS))
                .build());

    }
}
