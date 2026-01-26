package com.shop.apiservice.dto.client.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.shop.shopcommon.util.DateUtil;
import lombok.Data;

import java.time.Instant;

@Data
public class ProfileChangeRequest {
    private String name;

    private String gender;

    @JsonProperty("phone_number")
    private String phoneNumber;

    private String address;

    @JsonProperty("date_of_birth")
    @JsonDeserialize(using = DateUtil.class)
    private Instant dateOfBirth;

    private String avatar;
}
