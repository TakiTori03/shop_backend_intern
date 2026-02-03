package com.shop.apiservice.dto.client.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.shop.shopcommon.constant.AppConstants;
import com.shop.shopcommon.constant.MessageKeys;
import com.shop.shopcommon.util.DateUtil;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.Instant;

@Data
public class ProfileChangeRequest {
    @NotBlank(message = MessageKeys.NAME_REQUIRED)
    @Size(min = 2, max = 50)
    private String name;

    @Pattern(regexp = AppConstants.GENDER_REG, message = MessageKeys.GENDER_INVALID)
    private String gender;

    @JsonProperty("phone_number")
    @Pattern(regexp = AppConstants.PHONE_NUMBER_REG, message = MessageKeys.PHONE_INVALID)
    private String phoneNumber;


    private String address;

    @JsonDeserialize(using = DateUtil.class)
    @JsonProperty("date_of_birth")
    @Past(message = MessageKeys.DOB_PAST)
    private Instant dateOfBirth;

    private String avatar;
}
