package com.shop.apiservice.dto.auth;

import com.shop.shopcommon.constant.AppConstants;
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
public class RegisterRequest {

    @NotBlank(message = MessageKeys.EMAIL_REQUIRED)
    @Email(message = MessageKeys.INVALID_EMAIL_FORMAT, regexp = AppConstants.EMAIL_REG)
    private String email;

    @NotBlank(message = MessageKeys.PASSWORD_REQUIRED)
    @Size(min = 6, max = 30, message = MessageKeys.PASSWORD_LENGTH_INVALID)
    private String password;

    @NotBlank(message = MessageKeys.NAME_REQUIRED)
    private String name;
}
