package com.shop.shopcommon.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.shop.shopcommon.util.DateUtil;
import lombok.Data;

import java.time.Instant;

@Data
public abstract class TimeResponse {
    @JsonProperty("createdAt")
    @JsonDeserialize(using = DateUtil.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    protected Instant createdAt;

    @JsonProperty("updatedAt")
    @JsonDeserialize(using = DateUtil.class)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    protected Instant updatedAt;
}
