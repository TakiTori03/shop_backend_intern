package com.shop.apiservice.dto.auth;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.shop.shopcommon.dto.TimeResponse;
import com.shop.shopcommon.util.DateUtil;
import lombok.Data;

import java.time.Instant;

@Data
public class UserResponse extends TimeResponse {
    private Long id;

    private String email;

    private String name;

    private String gender;

    @JsonProperty("phone_number")
    private String phoneNumber;

    private String address;

    @JsonProperty("date_of_birth")
    @JsonDeserialize(using = DateUtil.class)
    private Instant dateOfBirth;

    private String avatar;

    private Integer status;

    private String role;

}
