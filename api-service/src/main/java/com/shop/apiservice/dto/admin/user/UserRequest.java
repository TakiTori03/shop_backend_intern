package com.shop.apiservice.dto.admin.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.shop.shopcommon.constant.AppConstants;
import com.shop.shopcommon.constant.MessageKeys;
import com.shop.shopcommon.util.DateUtil;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Range;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRequest {

    @NotBlank(groups = OnCreate.class, message = MessageKeys.EMAIL_REQUIRED)
    @Email(message = MessageKeys.INVALID_EMAIL_FORMAT, regexp = AppConstants.EMAIL_REG)
    private String email;

    @NotBlank(groups = OnCreate.class, message = MessageKeys.NAME_REQUIRED)
    @Size(min = 2, max = 50)
    private String name;

    @Pattern(regexp = AppConstants.GENDER_REG, message = MessageKeys.GENDER_INVALID)
    private String gender;

    @JsonProperty("phone_number")
    @Pattern(regexp = AppConstants.PHONE_NUMBER_REG, message = MessageKeys.PHONE_INVALID)
    private String phoneNumber;

    private String address;

    @JsonProperty("date_of_birth")
    @Past(message = MessageKeys.DOB_PAST)
    @JsonDeserialize(using = DateUtil.class)
    private Instant dateOfBirth;

    private String avatar;

    @NotNull(groups = OnCreate.class)
    @Range(min = 0, max = 2, message = MessageKeys.STATUS_INVALID)
    private Integer status; // (0): NOT_ACTIVATED, (1): ACTIVATED, (2): BANNED

    @NotBlank(groups = OnCreate.class)
    @Pattern(regexp = AppConstants.ROLE_REG, message = MessageKeys.ROLE_INVALID)
    private String role;

    public interface OnCreate {
    }

    public interface OnUpdate {
    }

}
