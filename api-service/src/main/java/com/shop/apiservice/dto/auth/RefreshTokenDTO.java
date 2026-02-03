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
public class RefreshTokenDTO {

    @NotBlank(message = MessageKeys.REFRESH_TOKEN_REQUIRED)
    @JsonProperty("refresh_token")
    @Size(min = 10, max = 50, message = MessageKeys.REFRESH_TOKEN_INVALID)
    private String refreshToken;
}
