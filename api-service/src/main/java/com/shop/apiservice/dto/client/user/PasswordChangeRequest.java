package com.shop.apiservice.dto.client.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.shop.shopcommon.constant.MessageKeys;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PasswordChangeRequest {

    @NotBlank(message = MessageKeys.PASSWORD_REQUIRED)
    @JsonProperty("current_password")
    private String currentPassword;

    @NotBlank(message = MessageKeys.RETYPE_PASSWORD_REQUIRED)
    @Size(min = 6, max = 30, message = MessageKeys.PASSWORD_LENGTH_INVALID)
    @JsonProperty("new_password")
    private String newPassword;
}
