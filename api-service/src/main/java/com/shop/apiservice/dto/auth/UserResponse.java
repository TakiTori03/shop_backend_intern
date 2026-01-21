package com.shop.apiservice.dto.auth;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.shop.shopcommon.util.DateUtil;
import lombok.Data;

import java.time.Instant;

@Data
public class UserResponse {
    private Long id;

    private String email;

    private String name;

    private String gender;

    @JsonProperty("phone_number")
    private String phoneNumber;

    private String address;

    @JsonProperty("date_of_birth")
    @JsonDeserialize(using = DateUtil.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd", timezone = "UTC")
    private Instant dateOfBirth;

    private String avatar;

    private Integer status;

    private String role;

    private Instant createdAt;

    private Instant updatedAt;
}
