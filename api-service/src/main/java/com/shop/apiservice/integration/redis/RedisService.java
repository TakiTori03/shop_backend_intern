package com.shop.apiservice.integration.redis;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.shop.apiservice.dto.client.product.ClientProductDetailResponse;
import com.shop.apiservice.dto.client.product.ClientProductResponse;
import com.shop.shopcommon.constant.MailActionType;
import com.shop.shopcommon.constant.RedisKeys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RedisService {

    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;
    private final Random random = new Random();

    // ========================================================================
    // AUTHENTICATION & SESSIONS
    // ========================================================================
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


    public boolean isBlacklisted(String jti) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(RedisKeys.BLACKLIST_PREFIX + jti));
    }

    public void deleteRefreshToken(Long userId, String token) {

        String tokenKey = RedisKeys.REFRESH_TOKEN_PREFIX + token;
        String userSetKey = RedisKeys.USER_SESSIONS_PREFIX + userId;

        redisTemplate.delete(tokenKey);
        redisTemplate.opsForSet().remove(userSetKey, token);
    }

    //get refreshToken value cache
    public String getStoredValue(String token) {
        return (String) redisTemplate.opsForValue().get(RedisKeys.REFRESH_TOKEN_PREFIX + token);
    }

    // ========================================================================
    // ACTION KEYS (OTP, Activation, Reset Password)
    // ========================================================================
    public void saveActionKey(String email, String code, MailActionType mailActionType) {
        String key = mailActionType == MailActionType.ACTIVATED_ACCOUNT ? RedisKeys.ACTIVATE_KEY_PREFIX + email : RedisKeys.RESET_KEY_PREFIX + email;

        redisTemplate.opsForValue().set(key, code, mailActionType == MailActionType.ACTIVATED_ACCOUNT ? 1440 : 15, TimeUnit.MINUTES);
    }

    public String getValidActionCode(String email, MailActionType mailActionType) {
        String prefix = mailActionType == MailActionType.ACTIVATED_ACCOUNT ? RedisKeys.ACTIVATE_KEY_PREFIX : RedisKeys.RESET_KEY_PREFIX;
        return (String) redisTemplate.opsForValue().get(prefix + email);
    }

    public void deleteValidationCode(String email, MailActionType mailActionType) {
        String prefix = (mailActionType == MailActionType.ACTIVATED_ACCOUNT) ? RedisKeys.ACTIVATE_KEY_PREFIX : RedisKeys.RESET_KEY_PREFIX;
        redisTemplate.delete(prefix + email);
    }

    // ========================================================================
    // View Count Feature
    // ========================================================================
    public void incrementViewCount(String slug) {
        String key = RedisKeys.VIEW_COUNT_KEY + slug;
        redisTemplate.opsForValue().increment(key);
    }

    public void setViewCount(String slug, Long count) {
        String key = RedisKeys.VIEW_COUNT_KEY + slug;
        redisTemplate.opsForValue().set(key, String.valueOf(count));
    }

    public Set<String> getAllViewCountKeys() {
        return redisTemplate.keys(RedisKeys.VIEW_COUNT_KEY + "*");
    }

    public Long getViewCount(String slug) {
        String key = RedisKeys.VIEW_COUNT_KEY + slug;
        Object value = redisTemplate.opsForValue().get(key);
        if (value != null) {
            return Long.valueOf(value.toString());
        }
        return 0L;
    }

    // ========================================================================
    // PRODUCT & CATEGORY CACHING
    // ========================================================================
    public void saveProductDetail(String slug, ClientProductDetailResponse productResponse) {
        String key = RedisKeys.PRODUCT_DETAIL_PREFIX + slug;
//        long ttl = "NULL".equals(productResponse) ? 10 : (1440 + random.nextInt(60));
        redisTemplate.opsForValue().set(key, productResponse, 1440 + random.nextInt(60), TimeUnit.MINUTES);
    }

    public ClientProductDetailResponse getCachedProduct(String slug) {
        try {
            Object data = redisTemplate.opsForValue().get(RedisKeys.PRODUCT_DETAIL_PREFIX + slug);
            if (data == null) return null;

            return objectMapper.convertValue(data, new TypeReference<ClientProductDetailResponse>() {
            });
        } catch (Exception e) {
            log.error("Redis Cache Error: {}", e.getMessage());
            return null;
        }
    }

    public void clearProductRelatedCache(String slug) {

        redisTemplate.delete(RedisKeys.PRODUCT_DETAIL_PREFIX + slug);
        String pattern = RedisKeys.PRODUCT_LIST_PREFIX + "*";
        scanAndDelete(pattern);

        log.info("Cache cleared for slug: {} and pattern: {}", slug, pattern);
    }

    public void saveProductList(Page<ClientProductResponse> listResponse) {
        redisTemplate.opsForValue().set(RedisKeys.PRODUCT_LIST_PREFIX, listResponse, 60, TimeUnit.MINUTES);
    }

    public Page<ClientProductResponse> getCachedProductList() {
        try {
            Object data = redisTemplate.opsForValue().get(RedisKeys.PRODUCT_LIST_PREFIX);
            if (data == null) return null;

            // Dùng ObjectMapper để convert về đúng DTO
            return objectMapper.convertValue(data, new TypeReference<Page<ClientProductResponse>>() {
            });
        } catch (Exception e) {
            log.error("Redis Cache Error: {}", e.getMessage());
            return null;
        }
    }

    private void scanAndDelete(String pattern) {
        ScanOptions options = ScanOptions.scanOptions().match(pattern).count(100).build();
        redisTemplate.executeWithStickyConnection(connection -> {
            try (Cursor<byte[]> cursor = connection.keyCommands().scan(options)) {
                while (cursor.hasNext()) {
                    connection.keyCommands().del(cursor.next());
                }
            }
            return null;
        });
    }
}
