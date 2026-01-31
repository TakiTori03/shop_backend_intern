package com.shop.apiservice.dto.auth;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.shop.shopcommon.dto.TimeResponse;
import com.shop.shopcommon.entity.User;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.Instant;

@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserInfoDTO extends TimeResponse implements Serializable {
    private Long id;

    @JsonProperty("email")
    private String email;

    @JsonProperty("name")
    @NotNull(message = "field name is not accept null")
    private String name;

    private String gender;

    @JsonProperty("phone_number")
    private String phoneNumber;

    private String address;

    @JsonProperty("date_of_birth")
//    @JsonDeserialize(using = DateUtil.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Instant dateOfBirth;

    private Integer status = 0;

    @JsonProperty("avatar")
    private String avatar;

    @JsonProperty("role")
    private String role;

    public UserInfoDTO(User user) {
        this.id = user.getId();
        this.email = user.getEmail();
        this.name = user.getName();
        this.address = user.getAddress();
        this.phoneNumber = user.getPhoneNumber();
        this.dateOfBirth = user.getDateOfBirth();
        this.gender = (user.getGender() != null) ? user.getGender().toString() : "UNKNOWN";
        this.status = user.getStatus();
        this.avatar = user.getAvatar();
        this.role = user.getRole().getName();
        super.setCreatedAt(user.getCreatedAt());
        super.setUpdatedAt(user.getUpdatedAt());
    }
}
