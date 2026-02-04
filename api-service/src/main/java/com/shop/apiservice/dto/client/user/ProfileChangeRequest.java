package com.shop.apiservice.dto.client.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.shop.shopcommon.constant.AppConstants;
import com.shop.shopcommon.constant.MessageKeys;
import com.shop.shopcommon.util.DateUtil;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.Instant;

@Data
public class ProfileChangeRequest {
    @NotBlank(message = MessageKeys.NAME_REQUIRED)
    @Size(min = 2, max = 50)
    private String name;

    @Pattern(regexp = AppConstants.GENDER_REG, message = MessageKeys.GENDER_INVALID)
    @NotBlank
    private String gender;

    @JsonProperty("phone_number")
    @Pattern(regexp = AppConstants.PHONE_NUMBER_REG, message = MessageKeys.PHONE_INVALID)
    @NotBlank()
    private String phoneNumber;


    @NotBlank
    private String address;

    @JsonDeserialize(using = DateUtil.class)
    @JsonProperty("date_of_birth")
    @Past(message = MessageKeys.DOB_PAST)
    @NotNull
    private Instant dateOfBirth;

    @NotBlank
    private String avatar;
}
