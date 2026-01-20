package com.shop.apiservice.repository;

import com.shop.shopcommon.entity.User;
import com.shop.shopcommon.entity.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserSessionRepository extends JpaRepository<UserSession, Long> {
    Optional<UserSession> findByUserAndDeviceId(User user, String deviceId);

    List<UserSession> findByUser(User user);

    Optional<UserSession> findByJti(String jti);

    List<UserSession> findByUserId(Long userId);
}
