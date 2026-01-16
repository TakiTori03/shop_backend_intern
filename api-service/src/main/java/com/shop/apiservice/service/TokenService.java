package com.shop.apiservice.service;

import com.shop.apiservice.entity.Token;
import com.shop.apiservice.entity.User;

public interface TokenService {
    public Token addTokenEndRefreshToken(User user, String token);

    public Token verifyRefreshToken(String refreshToken);

    public void deleteTokenWithToken(Token token);

    public void deleteTokenWithJwt(String jwt);

}
