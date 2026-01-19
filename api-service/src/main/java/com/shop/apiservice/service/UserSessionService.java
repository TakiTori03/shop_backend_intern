package com.shop.apiservice.service;

import com.shop.apiservice.dto.auth.LoginResponse;
import com.shop.apiservice.dto.auth.TokenDTO;
import com.shop.apiservice.entity.User;
import org.springframework.security.core.Authentication;

public interface UserSessionService {
    public TokenDTO updatedSessionAndCreateToken(User user, String deviceId, Authentication authentication);
    public void deleteSessionByToken(String token);

    public LoginResponse refreshToken(String refreshToken);
}
