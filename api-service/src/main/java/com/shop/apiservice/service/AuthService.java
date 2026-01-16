package com.shop.apiservice.service;

import com.shop.apiservice.dto.auth.UserInfoDTO;
import com.shop.apiservice.entity.Token;
import com.shop.apiservice.entity.User;

import java.util.Optional;

public interface AuthService  {
    public User registerUser(UserInfoDTO userDTO, String password);
    public Optional<User> activateRegistration(String key);
    public Token login(String email, String password);
    public Token refreshToken(String refreshToken);
    public Optional<User> forgetPassword(String email);
    public Optional<User> resetPassword(String newPassword, String key);
    public void logout(String jwt);
    public Optional<User> getUserWithAuthorities();
}
