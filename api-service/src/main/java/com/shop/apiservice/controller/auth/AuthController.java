package com.shop.apiservice.controller.auth;

import com.shop.apiservice.component.LocalizationUtil;
import com.shop.apiservice.dto.auth.*;
import com.shop.apiservice.service.UserService;
import com.shop.shopcommon.constant.AppConstants;
import com.shop.shopcommon.constant.MessageKeys;
import com.shop.shopcommon.dto.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @PostMapping("/registration")
    public ResponseEntity<ApiResponse<?>> registerAccount(@Valid @RequestBody RegisterRequest request) {
        userService.registerUser(request);

        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message(LocalizationUtil.toLocale(MessageKeys.REGISTER_ACCOUNT_SUCCESS))
                .build());
    }

    @PostMapping("/registration/resend")
    public ResponseEntity<ApiResponse<?>> resendActivation(@Valid @RequestBody EmailDTO request) {
        userService.resendActivationKey(request.getEmail());
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message(LocalizationUtil.toLocale(MessageKeys.ACCOUNT_RESEND_ACTIVATEDKEY_SUCCESS))
                .build());
    }

    @GetMapping("/registration/confirm")
    public ResponseEntity<ApiResponse<?>> activateAccount(@RequestParam(value = "email") String email, @RequestParam(value = "key") String key, HttpServletResponse response)
            throws IOException {

        userService.activateRegistration(email, key);

        // Redirect to the login page on the frontend
        response.sendRedirect(AppConstants.FRONTEND_HOST + "/login");
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message(LocalizationUtil.toLocale(MessageKeys.ACTIVE_ACCOUNT_SUCCESS))
                .build());
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> login(@Valid @RequestBody LoginRequest userDTO, HttpServletRequest request) {
        log.debug("Login request: {}", userDTO);
        String userAgent = request.getHeader("User-Agent");
        String ipAddress = request.getRemoteAddr();


        LoginResponse response = userService.login(userDTO.getEmail(), userDTO.getPassword(), userDTO.getDeviceId(), userAgent, ipAddress);

        //set beartoken vao header
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setBearerAuth(response.getAccessToken());

        return ResponseEntity.ok()
                .headers(httpHeaders)
                .body(ApiResponse.builder()
                        .success(true)
                        .message(LocalizationUtil.toLocale(MessageKeys.LOGIN_SUCCESS))
                        .payload(response)
                        .build());

    }

    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<?>> refreshToken(@Valid @RequestBody RefreshTokenDTO request) {

        LoginResponse response = userService.refreshToken(request.getRefreshToken());

        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message(LocalizationUtil.toLocale(MessageKeys.REFRESH_TOKEN_SUCCESS))
                .payload(response)
                .build());

    }

    @PostMapping(path = "/forgot-password")
    public ResponseEntity<ApiResponse<?>> forgotPassword(@Valid @RequestBody EmailDTO request) {
        userService.forgetPassword(request.getEmail());
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .build());
    }

    @PutMapping(path = "/reset-password")
    public ResponseEntity<ApiResponse<?>> resetPassword(@Valid @RequestBody ForgotPasswordDTO forgotPasswordDTO,
                                                        @RequestParam(value = "email") String email,
                                                        @RequestParam(value = "key") String key
    ) {

        userService.resetPassword(forgotPasswordDTO.getNewPassword(),
                email, key);

        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message(LocalizationUtil.toLocale(MessageKeys.RESET_PASSWORD_SUCCESS))
                .build());

    }

    @GetMapping("/logout")
    public ResponseEntity<ApiResponse<?>> logout() {
        userService.logout();
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message(LocalizationUtil.toLocale(MessageKeys.LOGOUT_SUCCESS))
                .build());

    }

    @GetMapping("/logout-all")
    public ResponseEntity<ApiResponse<?>> logoutAll() {
        userService.logoutAllDevices();
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message(LocalizationUtil.toLocale(MessageKeys.LOGOUT_ALL_SUCCESS))
                .build());

    }


}
