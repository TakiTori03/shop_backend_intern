package com.shop.shopcommon.exception;


import com.shop.shopcommon.constant.MessageKeys;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

@Getter
@AllArgsConstructor
public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION(500, MessageKeys.APP_UNCATEGORIZED_500, HttpStatus.INTERNAL_SERVER_ERROR),
    INVALID_KEY(1001, MessageKeys.APP_AUTHORIZATION_403, HttpStatus.BAD_REQUEST),
    USER_EXISTED(1002, MessageKeys.USER_EXISTED, HttpStatus.BAD_REQUEST),
    USERNAME_INVALID(1003, MessageKeys.USER_ID_REQUIRED, HttpStatus.BAD_REQUEST),
    INVALID_PASSWORD(1004, MessageKeys.PASSWORD_NOT_MATCH, HttpStatus.BAD_REQUEST),
    USER_NOT_EXISTED(1005, MessageKeys.USER_NOT_FOUND, HttpStatus.NOT_FOUND),
    UNAUTHENTICATED(1006, MessageKeys.APP_AUTHORIZATION_403, HttpStatus.UNAUTHORIZED),
    UNAUTHORIZED(403, MessageKeys.APP_AUTHORIZATION_403, HttpStatus.FORBIDDEN),
    INVALID_DOB(1008, "Your age must be at least {min}", HttpStatus.BAD_REQUEST),
    ACCOUNT_NOT_ACTIVED(1009, MessageKeys.ACCOUNT_NOT_ACTIVATED, HttpStatus.FORBIDDEN),
    ACCOUNT_ACTIVATED(1013, MessageKeys.ACCOUNT_ACTIVATED, HttpStatus.BAD_REQUEST),
    EMAIL_PASSWORD_NOT_MATCH(1010, MessageKeys.PASSWORD_NOT_MATCH, HttpStatus.UNAUTHORIZED),
    INVALID_TOKEN(1011, MessageKeys.TOKEN_INVALID, HttpStatus.BAD_REQUEST),
    SESSION_NOT_EXISTED(1012, MessageKeys.SESSION_NOT_EXISTED, HttpStatus.BAD_REQUEST),
    RESET_TOKEN_ALREADY_SENT(1014, MessageKeys.ACCOUNT_RESETKEY_ALREADY_SENT, HttpStatus.BAD_REQUEST),
    ACCOUNT_IS_DELETED(1015, MessageKeys.ACCOUNT_IS_DELETED, HttpStatus.BAD_REQUEST),
    EMAIL_EXISTED(1002, MessageKeys.EMAIL_EXISTED, HttpStatus.BAD_REQUEST),
    REVIEW_NOT_ALLOWED(1003, MessageKeys.REVIEW_NOT_ALLOWED, HttpStatus.BAD_REQUEST),
    PRODUCT_ALREADY_DELETED(1005, MessageKeys.PRODUCT_ALREADY_DELETED, HttpStatus.BAD_REQUEST),
    USER_ALREADY_DELETED(1006, MessageKeys.ACCOUNT_IS_DELETED, HttpStatus.BAD_REQUEST);
    private final int code;
    private final String message;
    private final HttpStatusCode statusCode;
}
