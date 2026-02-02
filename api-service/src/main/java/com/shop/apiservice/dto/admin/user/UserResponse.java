package com.shop.apiservice.dto.admin.user;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.shop.shopcommon.dto.TimeResponse;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.Instant;

@EqualsAndHashCode(callSuper = true)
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
//    @JsonDeserialize(using = DateUtil.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Instant dateOfBirth;

    private String avatar;

    private Integer status;

    private String role;

}
