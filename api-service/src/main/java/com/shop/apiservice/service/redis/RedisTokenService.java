package com.shop.apiservice.service.redis;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class RedisTokenService {
    private final RedisTemplate<String, Object> redisTemplate;

    // Prefix để phân biệt các loại dữ liệu
    private static final String REFRESH_TOKEN_PREFIX = "auth:refresh:";
    private static final String BLACKLIST_PREFIX = "auth:blacklist:";

    /**
     * Lưu Refresh Token kèm thiết bị
     * TTL = thời gian sống của Refresh Token (vd: 30 ngày)
     */
    public void saveRefreshToken(Long userId, String deviceId, String token, Instant expiresAt) {
        //  Key chính dùng để tìm kiếm khi Refresh (Token là Key)
        String tokenKey = REFRESH_TOKEN_PREFIX + token;

        // Dữ liệu lưu trữ: userId và deviceId (để biết token này của ai, máy nào)
        String value = userId + ":" + deviceId;

        // Tính toán số giây còn lại từ bây giờ cho đến khi hết hạn
        long remainingSeconds = Duration
                .between(Instant.now(), expiresAt).getSeconds();

        // Nếu thời gian đã trôi qua (hết hạn), ta không lưu hoặc xử lý tùy logic
        if (remainingSeconds > 0) {
            // Lưu token vào Redis
            redisTemplate.opsForValue().set(tokenKey, value, remainingSeconds, TimeUnit.SECONDS);

        }
    }

    /**
     * Đưa Access Token vào Blacklist khi Logout
     * TTL = thời gian còn lại của Access Token (vd: 15 phút)
     */
    public void blacklistToken(String jti, long remainingSeconds) {
        String key = BLACKLIST_PREFIX + jti;
        redisTemplate.opsForValue().set(key, "revoked", remainingSeconds, TimeUnit.SECONDS);
    }

    /**
     * Kiểm tra Token có nằm trong danh sách đen không
     */
    public boolean isBlacklisted(String jti) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(BLACKLIST_PREFIX + jti));
    }

    public void deleteRefreshToken(String token) {

        //lay thong tin user + deviceId
        String value = (String) redisTemplate.opsForValue().get(REFRESH_TOKEN_PREFIX + token);
        if (value != null) {
            //  Xóa key chính
            redisTemplate.delete(REFRESH_TOKEN_PREFIX + token);
        }
    }

    public String getStoredValue(String token) {
        return (String) redisTemplate.opsForValue().get(REFRESH_TOKEN_PREFIX + token);
    }
}
