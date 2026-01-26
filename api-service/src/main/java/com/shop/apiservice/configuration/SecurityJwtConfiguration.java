package com.shop.apiservice.configuration;


import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.nimbusds.jose.util.Base64;
import com.shop.apiservice.integration.redis.RedisService;
import com.shop.apiservice.repository.UserRepository;
import com.shop.apiservice.security.SecurityUtils;
import com.shop.shopcommon.exception.AppException;
import com.shop.shopcommon.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.List;

@Configuration
@Slf4j
@RequiredArgsConstructor
public class SecurityJwtConfiguration {

    private final RedisService redisService;
    private final UserRepository userRepository;
    @Value("${jwt.base64-secret}")
    private String jwtKey;

    @Bean
    public JwtDecoder jwtDecoder() {
        NimbusJwtDecoder jwtDecoder = NimbusJwtDecoder.withSecretKey(getSecretKey())
                .macAlgorithm(SecurityUtils.JWT_ALGORITHM)
                .build();

        // 1. Validator mặc định (kiểm tra exp, nbf,...)
        OAuth2TokenValidator<Jwt> defaultValidator = JwtValidators.createDefault();

        // 2. Validator kiểm tra Blacklist (Sử dụng JTI)
        OAuth2TokenValidator<Jwt> blacklistValidator = jwt -> {
            String jti = jwt.getId(); // Lấy JTI từ claim "jti"
            log.debug("Checking JTI in blacklist: {}", jti);

            if (jti != null && redisService.isBlacklisted(jti)) {
                return OAuth2TokenValidatorResult.failure(
                        new OAuth2Error("token_revoked", "Token has been blacklisted", null)
                );
            }
            return OAuth2TokenValidatorResult.success();
        };

        // 3. Kết hợp cả hai
        OAuth2TokenValidator<Jwt> combinedValidator = new DelegatingOAuth2TokenValidator<>(
                defaultValidator,
                blacklistValidator
        );

        jwtDecoder.setJwtValidator(combinedValidator);
        return jwtDecoder;
    }

    @Bean
    public JwtEncoder jwtEncoder() {
        return new NimbusJwtEncoder(new ImmutableSecret<>(getSecretKey()));
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter grantedAuthoritiesConverter = new JwtGrantedAuthoritiesConverter();
        grantedAuthoritiesConverter.setAuthorityPrefix("");
        grantedAuthoritiesConverter.setAuthoritiesClaimName(SecurityUtils.AUTHORITIES_KEY);

        JwtAuthenticationConverter jwtAuthenticationConverter = new JwtAuthenticationConverter();
        jwtAuthenticationConverter.setJwtGrantedAuthoritiesConverter(grantedAuthoritiesConverter);
        return jwtAuthenticationConverter;
    }

    @Bean
    public UserDetailsService userDetailsService() {
        return email -> userRepository.findByEmail(email)
                .map(user -> {
                    // Kiểm tra trạng thái tài khoản
                    if (user.getStatus() != 1) {
                        throw new AppException(ErrorCode.ACCOUNT_NOT_ACTIVED) {
                        };
                    }
                    if (user.isDeleted()) {
                        throw new AppException(ErrorCode.ACCOUNT_IS_DELETED);
                    }

                    // Lấy quyền hạn (Role)
                    List<SimpleGrantedAuthority> authorities = List.of(
                            new SimpleGrantedAuthority(user.getRole().getName())
                    );

                    // Trả về đối tượng User của Spring Security
                    return new org.springframework.security.core.userdetails.User(
                            user.getEmail(),
                            user.getPassword(),
                            authorities
                    );
                })
                .orElseThrow(() -> new UsernameNotFoundException("User " + email + " was not found"));
    }

    private SecretKey getSecretKey() {
        byte[] keyBytes = Base64.from(jwtKey).decode();
        return new SecretKeySpec(keyBytes, 0, keyBytes.length, SecurityUtils.JWT_ALGORITHM.getName());
    }
}
