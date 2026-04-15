package com.shop.apiservice.service.impl;

import com.shop.apiservice.dto.admin.user.UserRequest;
import com.shop.apiservice.dto.admin.user.UserResponse;
import com.shop.apiservice.dto.auth.LoginResponse;
import com.shop.apiservice.dto.auth.RegisterRequest;
import com.shop.apiservice.dto.auth.TokenDTO;
import com.shop.apiservice.dto.auth.UserInfoDTO;
import com.shop.apiservice.integration.redis.RedisService;
import com.shop.apiservice.mapper.admin.UserMapper;
import com.shop.apiservice.repository.RoleRepository;
import com.shop.apiservice.repository.UserRepository;
import com.shop.apiservice.repository.specification.UserSpecs;
import com.shop.apiservice.security.SecurityUtils;
import com.shop.apiservice.service.UserService;
import com.shop.apiservice.service.UserSessionService;
import com.shop.shopcommon.constant.*;
import com.shop.shopcommon.dto.event.NotificationEvent;
import com.shop.shopcommon.entity.Role;
import com.shop.shopcommon.entity.User;
import com.shop.shopcommon.exception.AppException;
import com.shop.shopcommon.exception.ErrorCode;
import com.shop.shopcommon.exception.payload.ResourceNotFoundException;
import com.shop.shopcommon.util.RandomUtil;
import com.shop.shopcommon.util.SortUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserSessionService userSessionService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManagerBuilder authenticationManagerBuilder;
    private final RedisService redisService;
    private final ApplicationEventPublisher eventPublisher;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public void registerUser(RegisterRequest request) {
        log.info("Starting user registration for email: {}", request.getEmail());
        userRepository
                .findByEmail(request.getEmail())
                .ifPresent(user -> {
                            log.warn("Registration failed: Email {} already exists", request.getEmail());
                            throw new AppException(ErrorCode.USER_EXISTED);
                        }
                );

        User newUser = new User();

        //hash plaintext password
        String encryptedPassword = passwordEncoder.encode(request.getPassword());

        newUser.setEmail(request.getEmail());

        newUser.setPassword(encryptedPassword);

        newUser.setName(request.getName());

        newUser.setAvatar(AppConstants.DEFAULT_AVATAR);

        // new user is not active
        newUser.setStatus(0);

        //
        Role role = roleRepository.findById(RoleKeys.USER)
                .orElseThrow(() -> new ResourceNotFoundException(MessageKeys.ROLE_NOT_FOUND));

        newUser.setRole(role);

        User savedUser = userRepository.save(newUser);
        log.info("User registered successfully. ID: {} | Email: {}", savedUser.getId(), savedUser.getEmail());

        //tao activate key & save vao redis
        String activateKey = RandomUtil.generateActivationKey();
        redisService.saveActionKey(savedUser.getEmail(), activateKey, MailActionType.ACTIVATED_ACCOUNT);

        //ban su kien sang sang EventBridge
        sendNotification(savedUser.getEmail(), activateKey, MailActionType.ACTIVATED_ACCOUNT, "Activate account!");

    }

    @Override
    @Transactional
    public void activateRegistration(String email, String key) {
        log.debug("Đang kích hoạt tài khoản cho email: {}", email);
        User currentUser = userRepository.findByEmail(email).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        if (currentUser.getStatus() == 1) {
            throw new AppException(ErrorCode.ACCOUNT_ACTIVATED);
        }
        // Lấy mã code từ Redis dựa trên email
        String storedCode = redisService.getValidActionCode(email, MailActionType.ACTIVATED_ACCOUNT);

        //kiem tra tinh hop le
        if (storedCode == null || !storedCode.equals(key)) {
            log.warn("Mã kích hoạt không hợp lệ hoặc hết hạn: {}", email);
            throw new AppException(ErrorCode.INVALID_KEY);
        }

        //hop le & cap nhat status
        currentUser.setStatus(1);
        userRepository.save(currentUser);

        //xoa key trong redis
        redisService.deleteValidationCode(email, MailActionType.ACTIVATED_ACCOUNT);
        log.info("Kích hoạt thành công tài khoản: {} với ID: {}", email, currentUser.getId());
    }

    @Override
    @Transactional
    public void resendActivationKey(String email) {
        log.debug("Yêu cầu gửi lại mã kích hoạt cho email: {}", email);

        //kiem tra user co ton tai hay khong
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        //neu user da kich hoat
        if (user.getStatus() == 1) {
            throw new AppException(ErrorCode.ACCOUNT_ACTIVATED);
        }

        //tao activate key & save vao redis
        String newActivationKey = RandomUtil.generateActivationKey();
        redisService.saveActionKey(email, newActivationKey, MailActionType.ACTIVATED_ACCOUNT);

        //ban su kien sang kafka de Worker gui email
        sendNotification(email, newActivationKey, MailActionType.ACTIVATED_ACCOUNT, "Activate account!");

        log.info("Đã gửi lại email kích hoạt cho: {}", email);
    }

    @Override
    public LoginResponse login(String email, String password, String deviceId, String userAgent, String ipAddress) {

        // 1. Xác thực người dùng
        Authentication authentication;
        try {
            UsernamePasswordAuthenticationToken authenticationToken =
                    new UsernamePasswordAuthenticationToken(email, password);
            authentication = authenticationManagerBuilder.getObject().authenticate(authenticationToken);
            SecurityContextHolder.getContext().setAuthentication(authentication);
        } catch (BadCredentialsException e) {
            throw new AppException(ErrorCode.EMAIL_PASSWORD_NOT_MATCH);
        }

        //kiem tra user co ton tai hay khong
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(MessageKeys.USER_NOT_FOUND));


        // De UserSession xu ly check so luong session user & tao Token
        TokenDTO tokenDTO = userSessionService.updatedSessionAndCreateToken(user, deviceId, userAgent, ipAddress, authentication);

        return LoginResponse.builder()
                .accessToken(tokenDTO.getAccessToken())
                .refreshToken(tokenDTO.getRefreshToken())
                .user(new UserInfoDTO(user))
                .build();
    }

    @Override
    public LoginResponse refreshToken(String refreshToken) {
        //uy quyen cho userSessionService
        return userSessionService.refreshToken(refreshToken);
    }

    @Override
    public void forgetPassword(String email) {
        //kiem tra user co ton tai hay khong
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        //kiem tra user da kich hoat hay chua
        if (currentUser.getStatus() == 0) {
            throw new AppException(ErrorCode.ACCOUNT_NOT_ACTIVED);
        }

        //neu da co key reset trong redis
        if (redisService.getValidActionCode(email, MailActionType.RESET_PASSWORD) != null) {
            throw new AppException(ErrorCode.RESET_TOKEN_ALREADY_SENT);
        }

        //tao reset key & save vao redis
        String resetKey = RandomUtil.generateResetKey();
        redisService.saveActionKey(email, resetKey, MailActionType.RESET_PASSWORD);


        //ban su kien sang kafka de Worker gui email
        sendNotification(email, resetKey, MailActionType.RESET_PASSWORD, "Reset password!");
    }

    @Override
    @Transactional
    public void resetPassword(String newPassword, String email, String key) {
        log.debug("Reset user password for user with email: {}", email);

        //kiem tra key co hop le hay khong
        if (!redisService.getValidActionCode(email, MailActionType.RESET_PASSWORD).equals(key)) {
            throw new AppException(ErrorCode.INVALID_KEY);
        }

        //kiem tra user co ton tai hay khong
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_EXISTED));

        //kiem tra account da kich hoat hay chua
        if (currentUser.getStatus() == 0) {
            throw new AppException(ErrorCode.ACCOUNT_NOT_ACTIVED);
        }

        //ma hoa mat khau moi
        String encryptedPassword = passwordEncoder.encode(newPassword);

        //cap nhat mat khau
        currentUser.setPassword(encryptedPassword);
        userRepository.save(currentUser);

        log.info("Reset password successful for user with email: {}", email);

        //xoa key trong redis
        redisService.deleteValidationCode(email, MailActionType.RESET_PASSWORD);

        //invalid All Session User
        userSessionService.deleteALlSessionsByUserId(currentUser.getId());
        log.info("All sessions invalidated for user with email: {}", email);

    }

    @Override
    public void logout() {
        //lay jwt tu SecurityContext
        String token = SecurityUtils.getCurrentUserJWT()
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_TOKEN));

        //day xu ly cho userSessionService
        userSessionService.deleteSessionByToken(token);


    }

    @Override
    public void logoutAllDevices() {
        User currentUser = getUserWithAuthorities().orElseThrow(() -> new AppException(ErrorCode.INVALID_TOKEN));
        userSessionService.deleteALlSessionsByUserId(currentUser.getId());
    }


    @Transactional(readOnly = true)
    public Optional<User> getUserWithAuthorities() {
        return SecurityUtils.getCurrentUserLogin().flatMap(userRepository::findByEmail);
    }

    @Override
    public User updateProfile(String name, String gender, String phoneNumber, String address, String avatar, Instant dateOfBirth) {
        User user = getUserWithAuthorities().orElseThrow(() -> new AppException(ErrorCode.INVALID_TOKEN));
        user.setName(name);
        user.setGender(GenderEnum.fromString(gender));
        user.setPhoneNumber(phoneNumber);
        user.setAddress(address);
        user.setAvatar(avatar);
        user.setDateOfBirth(dateOfBirth);
        log.debug("Updated profile for user: {}", user);
        return userRepository.save(user);
    }

    @Override
    public void changePassword(String currentPassword, String newPassword) {
        User user = getUserWithAuthorities().orElseThrow(() -> new AppException(ErrorCode.INVALID_TOKEN));

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new AppException(ErrorCode.INVALID_PASSWORD);
        }
        String encryptedPassword = passwordEncoder.encode(newPassword);
        user.setPassword(encryptedPassword);
        log.debug("Updated password for user: {}", user);
        userRepository.save(user);
    }

    @Override
    public Page<UserResponse> getAllUsers(int page, int size, String filter, String sort, String search, Integer status, Boolean showDeleted) {
        Pageable pageable = (sort == null) ? PageRequest.of(page - 1, size) : PageRequest.of(page - 1, size, SortUtil.parse(sort));
        Specification<User> spec = UserSpecs.buildSpec(filter, search, status, showDeleted);
        Page<User> userPage = userRepository.findAll(spec, pageable);
        return userPage.map(userMapper::entityToResponse);
    }

    @Override
    @Transactional
    public UserResponse createUserByAdmin(UserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new AppException(ErrorCode.EMAIL_EXISTED);
        }

        User user = userMapper.requestToEntity(request);

        //tao pass ngau nhien cho user
        String plainPass = RandomUtil.generatePassword();
        user.setPassword(passwordEncoder.encode(plainPass));

        // set status active
        user.setStatus(1);

        user = userRepository.save(user);
        log.debug("Created Information for User: {}", user);

        //ban su kien sang kafka de Worker gui email

        sendNotification(request.getEmail(), plainPass, MailActionType.CREATED_ACCOUNT, "Created account!");
        return userMapper.entityToResponse(user);
    }

    @Override
    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ResourceName.USER, FieldName.ID, id));
        return userMapper.entityToResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateUser(Long id, UserRequest request) {
        final User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ResourceName.USER, FieldName.ID, id));

        Optional.ofNullable(request.getName()).ifPresent(user::setName);
        Optional.ofNullable(request.getPhoneNumber()).ifPresent(user::setPhoneNumber);
        Optional.ofNullable(request.getAddress()).ifPresent(user::setAddress);
        Optional.ofNullable(request.getAvatar()).ifPresent(user::setAvatar);
        Optional.ofNullable(request.getDateOfBirth()).ifPresent(user::setDateOfBirth);

        Optional.ofNullable(request.getGender())
                .ifPresent(g -> user.setGender(GenderEnum.fromString(g)));
        //thay doi status neu co
        Optional.ofNullable(request.getStatus()).ifPresent(user::setStatus);

        Optional.ofNullable(request.getRole()).ifPresent(role -> {
            if (!role.equals(user.getRole().getName())) {
                Role newRole = roleRepository.findById(role)
                        .orElseThrow(() -> new ResourceNotFoundException(ResourceName.ROLE, FieldName.ID, role));
                user.setRole(newRole);
            }
        });

        userRepository.save(user);
        return userMapper.entityToResponse(user);
    }

    @Override
    public void softDeleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ResourceName.USER, FieldName.ID, id));

        if (user.isDeleted()) {
            throw new AppException(ErrorCode.USER_ALREADY_DELETED);
        }
        
        String mailOrigin = user.getEmail();
        String nameOrigin = user.getName();

        user.maskDeleted();
        userRepository.save(user);
        log.debug("User with id: {} has been soft deleted", id);

        //xoa user session
        userSessionService.deleteALlSessionsByUserId(id);

        //ban su kien len eventBridge
        sendNotification(mailOrigin, nameOrigin, MailActionType.DELETED_ACCOUNT, "Account deleted!");
    }

    @Override
    public void resetPasswordByAdmin(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ResourceName.USER, FieldName.ID, id));

        //tao pass ngau nhien cho user
        String plainPass = RandomUtil.generatePassword();
        user.setPassword(passwordEncoder.encode(plainPass));

        userRepository.save(user);
        log.debug("Reset password for user: {}", user);

        //ban su kien sang kafka de Worker gui email
        sendNotification(user.getEmail(), plainPass, MailActionType.RESET_PASSS_ADMIN, "Account password rested!");
    }


    private void sendNotification(String email, String key, MailActionType type, String subject) {
        // Phát sự kiện nội bộ thay vì gọi trực tiếp Kafka
        eventPublisher.publishEvent(NotificationEvent.of(
                email,
                subject,
                type,
                Map.of("key", key)
        ));
    }


}
