package com.shop.apiservice.component;

import com.shop.apiservice.dto.auth.TokenDTO;
import com.shop.apiservice.security.SecurityUtils;
import com.shop.shopcommon.entity.User;
import com.shop.shopcommon.util.RandomUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtTokenUtil {

    private final JwtEncoder jwtEncoder;
    @Value("${jwt.expiration-token}")
    private long tokenValidityInSeconds;
    @Value("${jwt.expiration-refresh-token}")
    private long refreshTokenValidityInSeconds;

    public String generateAccessToken(String subject, String authorities, String jti) {

        Instant now = Instant.now();

        Instant validity = now.plus(this.tokenValidityInSeconds, ChronoUnit.SECONDS);

        // @formatter:off
            JwtClaimsSet claims = JwtClaimsSet.builder()
                    .issuedAt(now)
                    .expiresAt(validity)
                    .subject(subject)
                    .id(jti)
                    .claim(SecurityUtils.AUTHORITIES_KEY, authorities)
                    .build();

            JwsHeader jwsHeader = JwsHeader.with(SecurityUtils.JWT_ALGORITHM).build();
            return this.jwtEncoder.encode(JwtEncoderParameters.from(jwsHeader, claims)).getTokenValue();

    }

    public TokenDTO buildTokenDTO(String email, String authorities){
        String jti = UUID.randomUUID().toString();
        String accessToken = generateAccessToken(email, authorities, jti);
        String refreshToken = RandomUtil.generateRefreshToken();
        Instant now = Instant.now();
        Instant validity = now.plus(this.tokenValidityInSeconds, ChronoUnit.SECONDS);
        Instant refreshValidity = now.plus(this.refreshTokenValidityInSeconds, ChronoUnit.SECONDS);
        return TokenDTO.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .jti(jti)
                .accessExpiresAt( validity)
                .refreshExpiresAt(refreshValidity)
                .build();
    }

    public TokenDTO createTokenDTOFromAuthentication(Authentication authentication) {

        return buildTokenDTO(authentication.getName(), authentication.getAuthorities().stream().map(GrantedAuthority::getAuthority).collect(Collectors.joining(" ")));
    }

    public TokenDTO createTokenDTOFromUser(User user) {
        return  buildTokenDTO(user.getEmail(), user.getRole().getName());
    }
}