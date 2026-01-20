package com.shop.apiservice.integration.redis;

import com.shop.shopcommon.constant.ActionType;
import com.shop.shopcommon.constant.RedisKeys;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RedisService {


    private final RedisTemplate<String, Object> redisTemplate;

    /**
     * Lưu Refresh Token kèm thiết bị
     * TTL = thời gian sống của Refresh Token (vd: 30 ngày)
     */
    public void saveRefreshToken(Long userId, String deviceId, String token, Instant expiresAt) {
        //  Key chính dùng để tìm kiếm khi Refresh (Token là Key)
        String tokenKey = RedisKeys.REFRESH_TOKEN_PREFIX + token;
        String userSetKey = RedisKeys.USER_SESSIONS_PREFIX + userId;
        // Dữ liệu lưu trữ: userId và deviceId (để biết token này của ai, máy nào)
        String value = userId + ":" + deviceId;

        // Tính toán số giây còn lại từ bây giờ cho đến khi hết hạn
        long remainingSeconds = Duration
                .between(Instant.now(), expiresAt).getSeconds();

        // Nếu thời gian đã trôi qua (hết hạn), ta không lưu hoặc xử lý tùy logic
        if (remainingSeconds > 0) {
            // Lưu token vào Redis
            redisTemplate.opsForValue().set(tokenKey, value, remainingSeconds, TimeUnit.SECONDS);

            redisTemplate.opsForSet().add(userSetKey, token);
            redisTemplate.expire(userSetKey, remainingSeconds, TimeUnit.SECONDS);

        }
    }

    /**
     * Đưa Access Token vào Blacklist khi Logout
     * TTL = thời gian còn lại của Access Token (vd: 15 phút)
     */
    public void blacklistToken(String jti, long remainingSeconds) {
        String key = RedisKeys.BLACKLIST_PREFIX + jti;
        redisTemplate.opsForValue().set(key, "revoked", remainingSeconds, TimeUnit.SECONDS);
    }

    public void killAllSessions(Long userId) {
        String userSetKey = RedisKeys.USER_SESSIONS_PREFIX + userId;

        Set<Object> tokens = redisTemplate.opsForSet().members(userSetKey);

        if (tokens != null && !tokens.isEmpty()) {

            Set<String> keysToDelete = tokens.stream()
                    .map(t -> RedisKeys.REFRESH_TOKEN_PREFIX + t.toString())
                    .collect(Collectors.toSet());

            redisTemplate.delete(keysToDelete);
        }

        redisTemplate.delete(userSetKey);
    }

    /**
     * Kiểm tra Token có nằm trong danh sách đen không
     */
    public boolean isBlacklisted(String jti) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(RedisKeys.BLACKLIST_PREFIX + jti));
    }

    public void deleteRefreshToken(Long userId, String token) {

        String tokenKey = RedisKeys.REFRESH_TOKEN_PREFIX + token;
        String userSetKey = RedisKeys.USER_SESSIONS_PREFIX + userId;

        redisTemplate.delete(tokenKey);
        redisTemplate.opsForSet().remove(userSetKey, token);
    }

    public String getStoredValue(String token) {
        return (String) redisTemplate.opsForValue().get(RedisKeys.REFRESH_TOKEN_PREFIX + token);
    }

    public void saveActionKey(String email, String code, ActionType actionType) {
        String key = actionType == ActionType.ACTIVATED_ACCOUNT ? RedisKeys.ACTIVATE_KEY_PREFIX + email : RedisKeys.RESET_KEY_PREFIX + email;

        redisTemplate.opsForValue().set(key, code, actionType == ActionType.ACTIVATED_ACCOUNT ? 1440 : 15, TimeUnit.MINUTES);
    }

    public String getValidActionCode(String email, ActionType actionType) {
        String prefix = actionType == ActionType.ACTIVATED_ACCOUNT ? RedisKeys.ACTIVATE_KEY_PREFIX : RedisKeys.RESET_KEY_PREFIX;
        return (String) redisTemplate.opsForValue().get(prefix + email);
    }

    public void deleteValidationCode(String email, ActionType actionType) {
        String prefix = (actionType == ActionType.ACTIVATED_ACCOUNT) ? RedisKeys.ACTIVATE_KEY_PREFIX : RedisKeys.RESET_KEY_PREFIX;
        redisTemplate.delete(prefix + email);
    }

    public void incrementViewCount(String slug) {
        String key = RedisKeys.VIEW_COUNT_KEY + slug;
        redisTemplate.opsForValue().increment(key);
    }

    public Set<String> getAllViewCountKeys() {
        return redisTemplate.keys(RedisKeys.VIEW_COUNT_KEY + "*");
    }

    public Long getViewCountAndClear(String key) {
        Object value = redisTemplate.opsForValue().get(key);
        if (value != null) {
            // Xóa key để lượt xem không bị cộng dồn lặp lại ở chu kỳ sau
            redisTemplate.delete(key);
            return Long.valueOf(value.toString());
        }
        return 0L;
    }
}
