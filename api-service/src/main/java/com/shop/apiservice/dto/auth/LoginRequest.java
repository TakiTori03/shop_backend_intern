package com.shop.apiservice.dto.auth;

import com.shop.shopcommon.constant.MessageKeys;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequest {
    @NotBlank(message = MessageKeys.EMAIL_REQUIRED)
    @Email(message = MessageKeys.INVALID_EMAIL_FORMAT)
    private String email;

    @NotBlank(message = MessageKeys.PASSWORD_REQUIRED)
    @Size(min = 6, max = 30, message = MessageKeys.PASSWORD_LENGTH_INVALID)
    private String password;

    @NotBlank(message = MessageKeys.DEVICE_ID_REQUIRED)
    private String deviceId;
}
