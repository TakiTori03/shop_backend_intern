package com.shop.apiservice.service.impl;

import com.shop.apiservice.common.constant.AppConstant;
import com.shop.apiservice.component.JwtTokenUtil;
import com.shop.apiservice.dto.auth.LoginResponse;
import com.shop.apiservice.dto.auth.TokenDTO;
import com.shop.apiservice.dto.auth.UserInfoDTO;
import com.shop.apiservice.entity.User;
import com.shop.apiservice.entity.UserSession;
import com.shop.apiservice.exception.AppException;
import com.shop.apiservice.exception.ErrorCode;
import com.shop.apiservice.repository.UserRepository;
import com.shop.apiservice.repository.UserSessionRepository;
import com.shop.apiservice.service.UserSessionService;
import com.shop.apiservice.service.redis.RedisTokenService;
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
    private final RedisTokenService redisTokenService;
    private final JwtTokenUtil jwtTokenUtil;
    private final JwtDecoder jwtDecoder;

    @Override
    public TokenDTO updatedSessionAndCreateToken(User user, String deviceId, Authentication authentication) {

        List<UserSession> userSessions = userSessionRepository.findByUser(user);

        //loai bo cac session het han
        userSessions.forEach(userSession -> {if(userSession.getExpiresAt().isBefore(java.time.Instant.now())){
            log.debug("Deleting expired session: {}", userSession.getId());
            userSessionRepository.delete(userSession);}});

        //kiem tra so luong session hien tai cua user
        if(userSessions.size() >= AppConstant.DEFAULT_MAX_TOKEN_NUM){
            // Tìm session có ExpiresAt nhỏ nhất (sắp hết hạn nhất)
            UserSession oldestSession = userSessions.stream()
                    .min(Comparator.comparing(UserSession::getExpiresAt))
                    .orElse(userSessions.get(0));

            log.debug("Deleting expired session: {} & blacklist token with jti: {}", oldestSession.getId(), oldestSession.getJti());
            redisTokenService.blacklistToken(oldestSession.getJti(), Duration.between(Instant.now(), oldestSession.getExpiresAt()).getSeconds());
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
        session.setExpiresAt(tokenDTO.getRefreshExpiresAt());

        log.debug("updated session for user {} with device {}", user.getId(), deviceId);
        userSessionRepository.save(session);

        // 4. Lưu Redis (Để verify cực nhanh)
        redisTokenService.saveRefreshToken(user.getId(),deviceId , tokenDTO.getRefreshToken(), tokenDTO.getRefreshExpiresAt());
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
                    log.debug("Deleting session from DB: {}", session.getId());
                    userSessionRepository.delete(session);
                });

                // 3. Đưa vào Redis Blacklist (Để chặn Token ngay lập tức)
                if (expiry != null) {
                    long ttl = Duration.between(Instant.now(), expiry).getSeconds();
                    if (ttl > 0) {
                        redisTokenService.blacklistToken(jti, ttl);
                    }
                }
            }
        } catch (JwtException e) {
            log.error("Logout failed: Invalid token");
            throw new AppException(ErrorCode.INVALID_TOKEN);
        }
    }

    @Override
    public LoginResponse refreshToken(String refreshToken) {
        // 1. Kiểm tra token trong Redis
        String storedValue = redisTokenService.getStoredValue(refreshToken);
        if (storedValue == null) {
            log.warn("Refresh Token không tồn tại hoặc đã hết hạn");
            throw new AppException(ErrorCode.INVALID_TOKEN);
        }

        // 2. Trích xuất thông tin từ value (userId:deviceId)
        String[] parts = storedValue.split(":");
        Long userId = Long.parseLong(parts[0]);
        String deviceId = parts[1];

        // 3. (Tùy chọn) Kiểm tra User còn hoạt động trong DB không
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        //4. lay session hien tai cua user
        UserSession userSession = userSessionRepository.findByUserAndDeviceId(user, deviceId)
                .orElseThrow(() -> new AppException(ErrorCode.SESSION_NOT_EXISTED));


        // 5. Xóa token cũ ngay lập tức (Rotation) & blacklisted accessToken cu
        redisTokenService.deleteRefreshToken(refreshToken);
        redisTokenService.blacklistToken(userSession.getJti(), Duration.between(Instant.now(), userSession.getExpiresAt()).getSeconds());


        //6. tao token DTO moi
        TokenDTO newTokenDTO = jwtTokenUtil.createTokenDTOFromUser(user);

        //7 cap nhat session cua user
        userSession.setJti(newTokenDTO.getJti());
        userSession.setExpiresAt(newTokenDTO.getRefreshExpiresAt());

        log.debug("Refresh token for user {} with device {}", user.getId(), deviceId);
        userSessionRepository.save(userSession);

        //8. luu token moi vao redis
        redisTokenService.saveRefreshToken(user.getId(),deviceId , newTokenDTO.getRefreshToken(), newTokenDTO.getRefreshExpiresAt());

        log.info("User {} đã refresh token thành công trên thiết bị {}", user.getId(), deviceId);
        return LoginResponse.builder()
                .accessToken(newTokenDTO.getAccessToken())
                .refreshToken(newTokenDTO.getRefreshToken())
                .user(new UserInfoDTO(user))
                .build();
    }


}
