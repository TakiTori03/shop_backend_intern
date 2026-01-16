package com.shop.apiservice.service.impl;

import com.shop.apiservice.common.constant.AppConstant;
import com.shop.apiservice.common.constant.MessageKeys;
import com.shop.apiservice.entity.Token;
import com.shop.apiservice.entity.User;
import com.shop.apiservice.exception.payload.ResourceNotFoundException;
import com.shop.apiservice.repository.TokenRepository;
import com.shop.apiservice.service.TokenService;
import com.shop.apiservice.util.RandomUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class TokenServiceImpl implements TokenService {

    private final TokenRepository tokenRepository;



    @Value("${jwt.expiration-token}")
    private int expirationToken;

    @Value("${jwt.expiration-refresh-token}")
    private int expirationRefreshToken;

    // kiem tra so luong thiet bi dang nhap cung 1 account, tao token , save token
    @Transactional
    public Token addTokenEndRefreshToken(User user, String token) {
        List<Token> userTokens = tokenRepository.findByUser(user);

        int tokensCount = userTokens.size();

        // số lượng token vượt quá giới hạn => xoa token dau tien
        if (tokensCount >= AppConstant.DEFAULT_MAX_TOKEN_NUM) {

            Token deleteToken = userTokens.get(0);

            tokenRepository.delete(deleteToken);
            log.info("delete token: {}", deleteToken);
        }

        //tao token moi
        Token newToken = Token.builder()
                .user(user)
                .token(token)
                .refreshToken(RandomUtil.generateRefreshToken())
                .tokenType("Bearer")
                .expirationTime(Instant.now().plusMillis(expirationToken))
                .refreshExpirationTime(Instant.now().plusMillis(expirationRefreshToken))
                .revoked(false)
                .expired(false)
                .build();
        log.info("new token: {}", newToken);
        return tokenRepository.save(newToken);
    }

    public Token verifyRefreshToken(String refreshToken) {
        Token token = tokenRepository.findByRefreshToken(refreshToken)
                .orElseThrow(() -> new ResourceNotFoundException(MessageKeys.TOKEN_NOT_FOUND));

        if (token.getRefreshExpirationTime().compareTo(Instant.now()) < 0) {

            tokenRepository.delete(token);
            throw new RuntimeException("Refresh token expired");
        }

        return token;
    }

    public void deleteTokenWithToken(Token token) {
        tokenRepository.delete(token);
    }

    public void deleteTokenWithJwt(String jwt) {
        Token token = tokenRepository.findByToken(jwt)
                .orElseThrow(() -> new ResourceNotFoundException(MessageKeys.TOKEN_NOT_FOUND));

        log.debug("delete token: {}", token);
        tokenRepository.delete(token);
    }
}
