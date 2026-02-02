package com.shop.apiservice.service;

import com.shop.apiservice.dto.admin.user.UserRequest;
import com.shop.apiservice.dto.admin.user.UserResponse;
import com.shop.apiservice.dto.auth.LoginResponse;
import com.shop.apiservice.dto.auth.UserInfoDTO;
import com.shop.shopcommon.entity.User;
import org.springframework.data.domain.Page;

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


    public Page<UserResponse> getAllUsers(
            int page, int size, String filter, String sort,
            String search, Integer status, Boolean showDeleted);

    public UserResponse createUserByAdmin(UserRequest request);

    public UserResponse getUserById(Long id);

    public UserResponse updateUser(Long id, UserRequest request);

    public void softDeleteUser(Long id);

    public void resetPasswordByAdmin(Long id);

}
