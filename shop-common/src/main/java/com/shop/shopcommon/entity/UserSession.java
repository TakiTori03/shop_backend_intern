package com.shop.shopcommon.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "user_sessions")
public class UserSession extends BaseEntity {

    @Column(name = "device_id", nullable = false)
    private String deviceId;


    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "jti", nullable = false, unique = true)
    private String jti;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
