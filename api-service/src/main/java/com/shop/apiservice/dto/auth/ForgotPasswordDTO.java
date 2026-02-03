package com.shop.apiservice.dto.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.shop.shopcommon.constant.MessageKeys;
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
public class ForgotPasswordDTO {

    @NotBlank(message = MessageKeys.PASSWORD_REQUIRED)
    @Size(min = 6, max = 30, message = MessageKeys.PASSWORD_LENGTH_INVALID)
    @JsonProperty("new_password")
    private String newPassword;
}
