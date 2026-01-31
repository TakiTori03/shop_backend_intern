package com.shop.apiservice.dto.auth;

import com.shop.shopcommon.constant.MessageKeys;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class RegisterRequest extends UserInfoDTO {
    public static final int PASSWORD_MIN_LENGTH = 4;

    public static final int PASSWORD_MAX_LENGTH = 100;

    @Size(min = PASSWORD_MIN_LENGTH, max = PASSWORD_MAX_LENGTH, message = MessageKeys.PASSWORD_REQUIRED)
    @NotBlank(message = MessageKeys.PASSWORD_REQUIRED)
    private String password;
}
