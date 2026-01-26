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

    @Column(name = "acc_expires_at", nullable = false)
    private Instant accExpiresAt;

    @Column(name = "ref_expires_at", nullable = false)
    private Instant refExpiresAt;

    @Column(name = "jti", nullable = false, unique = true)
    private String jti;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "ip_address", length = 45)
    private String ipAddress;
    @Column(name = "user_agent")
    private String userAgent;

}
