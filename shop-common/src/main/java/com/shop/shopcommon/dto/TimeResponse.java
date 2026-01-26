package com.shop.shopcommon.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.shop.shopcommon.util.DateUtil;
import lombok.Data;

import java.time.Instant;

@Data
public class TimeResponse {
    @JsonProperty("createdAt")
    @JsonDeserialize(using = DateUtil.class)
    private Instant createdAt;

    @JsonProperty("updatedAt")
    @JsonDeserialize(using = DateUtil.class)
    private Instant updatedAt;
}
