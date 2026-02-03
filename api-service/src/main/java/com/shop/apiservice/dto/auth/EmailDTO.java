package com.shop.apiservice.dto.auth;

import com.shop.shopcommon.constant.AppConstants;
import com.shop.shopcommon.constant.MessageKeys;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmailDTO {

    @NotBlank(message = MessageKeys.EMAIL_REQUIRED)
    @Email(message = MessageKeys.INVALID_EMAIL_FORMAT, regexp = AppConstants.EMAIL_REG)
    private String email;
}
