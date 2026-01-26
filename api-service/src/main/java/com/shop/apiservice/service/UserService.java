package com.shop.apiservice.service;

import com.shop.apiservice.dto.auth.LoginResponse;
import com.shop.apiservice.dto.auth.UserInfoDTO;
import com.shop.shopcommon.entity.User;

import java.time.Instant;
import java.util.Optional;

public interface UserService {
    public User registerUser(UserInfoDTO userDTO, String password);

    public void activateRegistration(String email, String key);

    public void resendActivationKey(String email);

    public LoginResponse login(String email, String password, String deviceId, String userAgent, String ipAddress);

    public LoginResponse refreshToken(String refreshToken);

    public void forgetPassword(String email);

    public void resetPassword(String newPassword, String email, String key);

    public void logout();

    public void logoutAllDevices();

    public Optional<User> getUserWithAuthorities();

    public User updateProfile(String name, String gender, String phoneNumber, String address, String avatar, Instant dateOfBirth);

    public void changePassword(String currentPassword, String newPassword);

}
