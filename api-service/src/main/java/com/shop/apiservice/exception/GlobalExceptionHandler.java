package com.shop.apiservice.exception;


import com.shop.apiservice.component.LocalizationUtil;
import com.shop.shopcommon.constant.MessageKeys;
import com.shop.shopcommon.dto.ApiResponse;
import com.shop.shopcommon.exception.AppException;
import com.shop.shopcommon.exception.ErrorCode;
import com.shop.shopcommon.exception.payload.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // xu ly ngoai le lien quan du lieu
    @ExceptionHandler(value = {
            ResourceNotFoundException.class,
            InvalidParamException.class
    })
    public ResponseEntity<ApiResponse> handleSpecificExceptions(Exception e) {
        HttpStatus status = (e instanceof ResourceNotFoundException) ? HttpStatus.NOT_FOUND : HttpStatus.BAD_REQUEST;

        log.warn("[DATA_EXCEPTION] Type: {} | Message: {}", e.getClass().getSimpleName(), e.getMessage());

        return ResponseEntity.status(status).body(ApiResponse.<Void>builder()
                .success(false)
                .message(String.valueOf(status.value()))
                .error(e.getMessage())
                .build());
    }


    // xu ly ngoai le authenticated
    @ExceptionHandler({AuthenticationException.class, VerificationException.class, ExpiredTokenException.class})

    public ResponseEntity<ApiResponse> authenticationException(Exception e) {
        HttpStatus status = (e instanceof AccessDeniedException) ? HttpStatus.FORBIDDEN : HttpStatus.UNAUTHORIZED;
        String errorKey = (status == HttpStatus.FORBIDDEN) ? MessageKeys.APP_PERMISSION_DENY_EXCEPTION : MessageKeys.APP_AUTHORIZATION_403;

        log.warn("[SECURITY_EXCEPTION] Type: {} | Message: {}", e.getClass().getSimpleName(), e.getMessage());

        return ResponseEntity.status(status).body(ApiResponse.<Void>builder()
                .success(false)
                .message(String.valueOf(status.value()))
                .error(LocalizationUtil.toLocale(errorKey))
                .build());
    }

    // xu ly ngoai le runtime
    @ExceptionHandler(value = RuntimeException.class)
    ResponseEntity<ApiResponse<Void>> handlingRuntimeException(RuntimeException e) {
        log.error("[CRITICAL_SERVER_ERROR] ", e); // Log đầy đủ stack trace

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.<Void>builder()
                .success(false)
                .message(String.valueOf(HttpStatus.INTERNAL_SERVER_ERROR.value()))
                .error(LocalizationUtil.toLocale(MessageKeys.APP_UNCATEGORIZED_500))
                .build());
    }

    // xu ly ngoai le appException
    @ExceptionHandler(value = AppException.class)
    ResponseEntity<ApiResponse> handlingAppException(AppException e) {
        ErrorCode errorCode = e.getErrorCode();
        log.error("[BUSINESS_EXCEPTION] Code: {} | Message: {}", errorCode.getCode(), errorCode.getMessage());

        return ResponseEntity.status(errorCode.getStatusCode()).body(ApiResponse.<Void>builder()
                .success(false)
                .message(String.valueOf(errorCode.getCode()))
                .error(LocalizationUtil.toLocale(errorCode.getMessage()))
                .build());
    }

    // xu ly ngoai le Tu choi truy cap
    @ExceptionHandler({AccessDeniedException.class, RefreshTokenException.class})
    ResponseEntity<ApiResponse> handlingAccessDeniedException(AccessDeniedException exception) {
        ErrorCode errorCode = ErrorCode.UNAUTHORIZED;

        return ResponseEntity.status(errorCode.getStatusCode())
                .body(ApiResponse.builder()
                        .success(false)
                        .message(String.valueOf(errorCode.getCode()))
                        .error(errorCode.getMessage())
                        .build());
    }

    //ngoai le validation
    @ExceptionHandler(value = MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleValidationExceptions(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();


        ex.getBindingResult().getAllErrors().forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, LocalizationUtil.toLocale(errorMessage));
        });

        log.warn("[VALIDATION_ERROR] Path: {} | Errors: {}", ex.getObjectName(), errors);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ApiResponse.<Map<String, String>>builder()
                        .success(false)
                        .message(String.valueOf(HttpStatus.BAD_REQUEST.value()))
                        .error(LocalizationUtil.toLocale(MessageKeys.INVALID_REQUEST_DTO))
                        .payload(errors)
                        .build());
    }

}
