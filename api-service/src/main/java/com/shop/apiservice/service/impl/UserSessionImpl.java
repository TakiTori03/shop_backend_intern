package com.shop.apiservice.service.impl;

import com.shop.apiservice.component.JwtTokenUtil;
import com.shop.apiservice.dto.auth.LoginResponse;
import com.shop.apiservice.dto.auth.TokenDTO;
import com.shop.apiservice.dto.auth.UserInfoDTO;
import com.shop.apiservice.integration.redis.RedisService;
import com.shop.apiservice.repository.UserRepository;
import com.shop.apiservice.repository.UserSessionRepository;
import com.shop.apiservice.service.UserSessionService;
import com.shop.shopcommon.constant.AppConstants;
import com.shop.shopcommon.entity.User;
import com.shop.shopcommon.entity.UserSession;
import com.shop.shopcommon.exception.AppException;
import com.shop.shopcommon.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserSessionImpl implements UserSessionService {
    private final UserRepository userRepository;
    private final UserSessionRepository userSessionRepository;
    private final RedisService redisService;
    private final JwtTokenUtil jwtTokenUtil;
    private final JwtDecoder jwtDecoder;

    @Override
    public TokenDTO updatedSessionAndCreateToken(User user, String deviceId, String userAgent, String ipAddress, Authentication authentication) {

        log.info("Creating/Updating session for User ID: {} on Device: {}", user.getId(), deviceId);
        List<UserSession> userSessions = userSessionRepository.findByUser(user);

        // 1. Lọc và xóa các session đã hết hạn + chuẩn bị xóa session cũ nhất nếu quá giới hạn
        List<UserSession> expiredSessions = userSessions.stream()
                .filter(s -> s.getRefExpiresAt().isBefore(Instant.now()))
                .toList();

        if (!expiredSessions.isEmpty()) {
            log.debug("Cleaning up {} expired sessions for User ID: {}", expiredSessions.size(), user.getId());
            userSessionRepository.deleteAllInBatch(expiredSessions);
        }

        //kiem tra so luong session hien tai cua user
        if (userSessions.size() >= AppConstants.DEFAULT_MAX_TOKEN_NUM) {
            // Tìm session có ExpiresAt nhỏ nhất (sắp hết hạn nhất)
            UserSession oldestSession = userSessions.stream()
                    .min(Comparator.comparing(UserSession::getRefExpiresAt))
                    .orElse(userSessions.get(0));

            log.info("Max sessions reached for User ID: {}. Evicting oldest session ID: {} (JTI: {})",
                    user.getId(), oldestSession.getId(), oldestSession.getJti());
            if (oldestSession.getAccExpiresAt().isAfter(Instant.now())) {
                redisService.blacklistToken(oldestSession.getJti(), Duration.between(Instant.now(), oldestSession.getAccExpiresAt()).getSeconds());
            }
            userSessionRepository.delete(oldestSession);
        }

        //kiem tra va cap nhat session cua user&deviceId
        UserSession session = userSessionRepository
                .findByUserAndDeviceId(user, deviceId)
                .orElse(new UserSession());

        //tao token moi
        TokenDTO tokenDTO = jwtTokenUtil.createTokenDTOFromAuthentication(authentication);

        //cap nhat session
        session.setUser(user);
        session.setDeviceId(deviceId);
        session.setJti(tokenDTO.getJti());
        session.setUserAgent(userAgent);
        session.setIpAddress(ipAddress);
        session.setAccExpiresAt(tokenDTO.getAccessExpiresAt());
        session.setRefExpiresAt(tokenDTO.getRefreshExpiresAt());

        log.info("Session established successfully for User: {} | Device: {} | IP: {}", user.getEmail(), deviceId, ipAddress);
        userSessionRepository.save(session);

        // 4. Lưu Redis (Để verify cực nhanh)
        redisService.saveRefreshToken(user.getId(), deviceId, tokenDTO.getRefreshToken(), tokenDTO.getRefreshExpiresAt());
        return tokenDTO;
    }

    @Override
    public void deleteSessionByToken(String token) {
        try {
            // 1. Giải mã token để lấy JTI và thời gian hết hạn (Expiration)
            Jwt jwt = jwtDecoder.decode(token);
            String jti = jwt.getId();
            Instant expiry = jwt.getExpiresAt();

            if (jti != null) {
                // 2. Tìm và xóa Session trong DB
                userSessionRepository.findByJti(jti).ifPresent(session -> {
                    log.info("Logout: Deleting session ID: {} for User ID: {}", session.getId(), session.getUser().getId());
                    userSessionRepository.delete(session);
                });

                // 3. Đưa vào Redis Blacklist (Để chặn Token ngay lập tức)
                if (expiry != null) {
                    long ttl = Duration.between(Instant.now(), expiry).getSeconds();
                    if (ttl > 0) {
                        redisService.blacklistToken(jti, ttl);
                        log.debug("JTI: {} added to blacklist for {}s", jti, ttl);
                    }
                }
            }
        } catch (JwtException e) {
            log.warn("Logout attempt with invalid/expired token: {}", e.getMessage());
            throw new AppException(ErrorCode.INVALID_TOKEN);
        }
    }

    @Override
    @Transactional
    public void deleteALlSessionsByUserId(Long userId) {

        log.info("Action: KILL_ALL_SESSIONS for User ID: {}", userId);
        //lay toan bo session hien tai cua user
        List<UserSession> sessions = userSessionRepository.findByUserId(userId);

        if (!sessions.isEmpty()) {
            log.info("Revoking {} active sessions for User ID: {}", sessions.size(), userId);
            Instant now = Instant.now();

            // Blacklist hàng loạt Access Tokens còn hiệu lực
            sessions.stream()
                    .filter(session -> session.getAccExpiresAt().isAfter(now))
                    .forEach(session -> {
                        long remainingSeconds = Duration.between(now, session.getAccExpiresAt()).getSeconds();
                        redisService.blacklistToken(session.getJti(), remainingSeconds);
                    });

            // Xóa toàn bộ session trong DB
            userSessionRepository.deleteAllInBatch(sessions);
        }
        redisService.killAllSessions(userId);

        log.info("All sessions for User ID: {} have been purged", userId);
    }

    @Override
    public LoginResponse refreshToken(String refreshToken) {
        log.debug("Attempting to refresh token");
        // 1. Kiểm tra token trong Redis
        String storedValue = redisService.getStoredValue(refreshToken);
        if (storedValue == null) {
            log.warn("Refresh token failed: Token not found in Redis or expired");
            throw new AppException(ErrorCode.INVALID_TOKEN);
        }

        // 2. Trích xuất thông tin từ value (userId:deviceId)
        String[] parts = storedValue.split(":");
        Long userId = Long.parseLong(parts[0]);
        String deviceId = parts[1];

        // 3. (Tùy chọn) Kiểm tra User còn hoạt động trong DB không
        User user = userRepository.findById(userId)
                .orElseThrow(() -> {
                    log.error("Refresh token failed: User ID {} not found in DB", userId);
                    return new AppException(ErrorCode.USER_NOT_EXISTED);
                });

        //4. lay session hien tai cua user
        UserSession userSession = userSessionRepository.findByUserAndDeviceId(user, deviceId)
                .orElseThrow(() -> {
                    log.warn("Refresh token failed: No active session for User {} on Device {}", userId, deviceId);
                    return new AppException(ErrorCode.SESSION_NOT_EXISTED);
                });


        // 5. Xóa token cũ ngay lập tức (Rotation) & blacklisted accessToken cu
        redisService.deleteRefreshToken(userId, refreshToken);
        if (userSession.getAccExpiresAt().isAfter(Instant.now())) {
            redisService.blacklistToken(userSession.getJti(), Duration.between(Instant.now(), userSession.getAccExpiresAt()).getSeconds());
        }

        //6. tao token DTO moi
        TokenDTO newTokenDTO = jwtTokenUtil.createTokenDTOFromUser(user);

        //7 cap nhat session cua user
        userSession.setJti(newTokenDTO.getJti());
        userSession.setAccExpiresAt(newTokenDTO.getAccessExpiresAt());
        userSession.setRefExpiresAt(newTokenDTO.getRefreshExpiresAt());
        
        userSessionRepository.save(userSession);

        //8. luu token moi vao redis
        redisService.saveRefreshToken(user.getId(), deviceId, newTokenDTO.getRefreshToken(), newTokenDTO.getRefreshExpiresAt());

        log.info("Token refreshed successfully for User ID: {} on Device: {}", userId, deviceId);
        return LoginResponse.builder()
                .accessToken(newTokenDTO.getAccessToken())
                .refreshToken(newTokenDTO.getRefreshToken())
                .user(new UserInfoDTO(user))
                .build();
    }


}
