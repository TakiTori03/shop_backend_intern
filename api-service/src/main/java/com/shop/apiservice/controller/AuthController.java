package com.shop.apiservice.controller;

import com.shop.apiservice.common.constant.AppConstant;
import com.shop.apiservice.common.constant.FieldName;
import com.shop.apiservice.common.constant.MessageKeys;
import com.shop.apiservice.common.constant.ResourceName;
import com.shop.apiservice.dto.ApiResponse;
import com.shop.apiservice.dto.auth.*;
import com.shop.apiservice.entity.Token;
import com.shop.apiservice.entity.User;
import com.shop.apiservice.exception.AppException;
import com.shop.apiservice.exception.ErrorCode;
import com.shop.apiservice.exception.payload.ResourceNotFoundException;
import com.shop.apiservice.security.SecurityUtils;
import com.shop.apiservice.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final AuthService authService;

    @PostMapping("/registration")
    public ResponseEntity<ApiResponse<?>> registerAccount(@RequestBody RegisterRequest request){
        User user = authService.registerUser(request, request.getPassword());
//        mailService.sendActivationEmail(user);

        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .message(MessageKeys.REGISTER_ACCOUNT_SUCCESS)
                .build());
    }

    @PostMapping("/registration/confirm")
    public void activateAccount(@RequestParam(value = "key") String key, HttpServletResponse response)
            throws IOException {

        authService.activateRegistration(key)
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_KEY));

        // Redirect to the login page on the frontend
        response.sendRedirect(AppConstant.FRONTEND_HOST + "/login");
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<?>> login( @RequestBody LoginRequest request) {

        Token token = authService.login(request.getEmail(), request.getPassword());

        UserInfoDTO userResponse = new UserInfoDTO(token.getUser());

        //set beartoken vao header
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setBearerAuth(token.getToken());

        return  ResponseEntity.ok()
                .headers(httpHeaders)
                .body(ApiResponse.builder()
                .success(true)
                .payload(LoginResponse.builder()
                        .token(token.getToken())
                        .refreshToken(token.getRefreshToken())
                        .user(userResponse)
                        .build())
                        .build());

    }

    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<?>> refreshToken(@RequestBody RefreshTokenDTO request) {

        Token newToken = authService.refreshToken(request.getRefreshToken());
        UserInfoDTO userResponse = new UserInfoDTO(newToken.getUser());

        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .payload(LoginResponse.builder()
                        .token(newToken.getToken())
                        .refreshToken(newToken.getRefreshToken())
                        .user(userResponse)
                        .build())
                .build());

    }

    @PostMapping(path = "/forgot-password")
    public void forgotPassword(@RequestBody EmailDTO request) {
        User user = authService.forgetPassword(request.getEmail()).orElseThrow(
                () -> new ResourceNotFoundException(ResourceName.USER, FieldName.EMAIL, request));

//        mailService.sendPasswordResetMail(user);

    }

    @PutMapping(path = "/reset-password")
    public ResponseEntity<ApiResponse<?>> resetPassword(@RequestBody ForgotPasswordDTO forgotPasswordDTO,
                                                        @RequestParam(value = "key") String key) {


        authService.resetPassword(forgotPasswordDTO.getNewPassword(),
                key).orElseThrow(() -> new ResourceNotFoundException(MessageKeys.USER_NOT_FOUND));

        return ResponseEntity.ok(ApiResponse.builder()
                .success(true).build());

    }

    @GetMapping("/logout")
    public ResponseEntity<ApiResponse<?>> logout() {

        String jwt = SecurityUtils.getCurrentUserJWT()
                .orElseThrow(() -> new ResourceNotFoundException(MessageKeys.ACCOUNT_NOT_LOGIN));

        authService.logout(jwt);
        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .build());

    }

    @GetMapping("/info")
    public ResponseEntity<ApiResponse<?>> getUserInfo() {

        UserInfoDTO userResponse = authService
                .getUserWithAuthorities()
                .map(UserInfoDTO::new)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        return ResponseEntity.ok(ApiResponse.builder()
                .success(true)
                .payload(userResponse)
                .build());

    }
}
