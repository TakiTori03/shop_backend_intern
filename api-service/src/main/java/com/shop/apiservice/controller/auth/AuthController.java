package com.shop.apiservice.controller.auth;

import com.shop.apiservice.dto.auth.*;
import com.shop.apiservice.service.UserService;
import com.shop.shopcommon.constant.AppConstants;
import com.shop.shopcommon.constant.MessageKeys;
import com.shop.shopcommon.dto.ApiResponse;
import com.shop.shopcommon.exception.AppException;
import com.shop.shopcommon.exception.ErrorCode;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/registration")
    public ResponseEntity<ApiResponse<?>> registerAccount(@RequestBody RegisterRequest request) {
        userService.registerUser(request, request.getPassword());

        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message(MessageKeys.REGISTER_ACCOUNT_SUCCESS)
                .build());
    }

    @PostMapping("/registration/resend")
    public ResponseEntity<ApiResponse<?>> resendActivation(@RequestBody EmailDTO request) {
        userService.resendActivationKey(request.getEmail());
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message(MessageKeys.ACCOUNT_RESEND_ACTIVATEDKEY_SUCCESS)
                .build());
    }

    @GetMapping("/registration/confirm")
    public void activateAccount(@RequestParam(value = "email") String email, @RequestParam(value = "key") String key, HttpServletResponse response)
            throws IOException {

        userService.activateRegistration(email, key);

        // Redirect to the login page on the frontend
        response.sendRedirect(AppConstants.FRONTEND_HOST + "/login");
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> login(@RequestBody LoginRequest request) {

        LoginResponse response = userService.login(request.getEmail(), request.getPassword(), request.getDeviceId());

        //set beartoken vao header
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setBearerAuth(response.getAccessToken());

        return ResponseEntity.ok()
                .headers(httpHeaders)
                .body(ApiResponse.builder()
                        .success(true)
                        .payload(response)
                        .build());

    }

    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<?>> refreshToken(@RequestBody RefreshTokenDTO request) {

        LoginResponse response = userService.refreshToken(request.getRefreshToken());

        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .payload(response)
                .build());

    }

    @PostMapping(path = "/forgot-password")
    public ResponseEntity<ApiResponse<?>> forgotPassword(@RequestBody EmailDTO request) {
        userService.forgetPassword(request.getEmail());
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .build());
    }

    @PutMapping(path = "/reset-password")
    public ResponseEntity<ApiResponse<?>> resetPassword(@RequestBody ForgotPasswordDTO forgotPasswordDTO,
                                                        @RequestParam(value = "email") String email,
                                                        @RequestParam(value = "key") String key
    ) {


        userService.resetPassword(forgotPasswordDTO.getNewPassword(),
                email, key);

        return ResponseEntity.ok(ApiResponse.builder()
                .success(true).build());

    }

    @GetMapping("/logout")
    public ResponseEntity<ApiResponse<?>> logout() {
        userService.logout();
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .build());

    }

    @GetMapping("/logout-all")
    public ResponseEntity<ApiResponse<?>> logoutAll() {
        userService.logoutAllDevices();
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .build());

    }

    @GetMapping("/info")
    public ResponseEntity<ApiResponse<?>> getUserInfo() {

        UserInfoDTO userResponse = userService
                .getUserWithAuthorities()
                .map(UserInfoDTO::new)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .payload(userResponse)
                .build());

    }
}
