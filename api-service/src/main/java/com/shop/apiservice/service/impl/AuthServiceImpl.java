package com.shop.apiservice.service.impl;

import com.shop.apiservice.integration.kafka.KafkaProducerService;
import com.shop.apiservice.integration.redis.RedisService;
import com.shop.shopcommon.constant.ActionType;
import com.shop.shopcommon.constant.MessageKeys;
import com.shop.shopcommon.constant.RoleKeys;
import com.shop.apiservice.dto.auth.LoginResponse;
import com.shop.apiservice.dto.auth.TokenDTO;
import com.shop.apiservice.dto.auth.UserInfoDTO;
import com.shop.apiservice.entity.Role;
import com.shop.apiservice.entity.User;
import com.shop.shopcommon.dto.event.NotificationEvent;
import com.shop.shopcommon.exception.AppException;
import com.shop.shopcommon.exception.ErrorCode;
import com.shop.shopcommon.exception.payload.ResourceNotFoundException;
import com.shop.apiservice.repository.RoleRepository;
import com.shop.apiservice.repository.UserRepository;
import com.shop.apiservice.security.SecurityUtils;
import com.shop.apiservice.service.AuthService;
import com.shop.apiservice.service.UserSessionService;
import com.shop.shopcommon.util.RandomUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuthServiceImpl implements AuthService {
    private final UserRepository  userRepository;
    private final RoleRepository roleRepository;
    private final UserSessionService userSessionService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManagerBuilder authenticationManagerBuilder;
    private final RedisService redisTokenService;
    private final KafkaProducerService kafkaProducerService;

    @Override
    @Transactional
    public User registerUser(UserInfoDTO userDTO, String password) {
        userRepository
                .findByEmail(userDTO.getEmail())
                .ifPresent(existingUser -> {
                    boolean removed = removeNonActivatedUser(existingUser);
                    if (!removed) {
                        throw new AppException(ErrorCode.USER_EXISTED);
                    }
                });

        User newUser = new User();
        //hash  plaintext password
        String encryptedPassword = passwordEncoder.encode(password);

        newUser.setEmail(userDTO.getEmail());

        newUser.setPassword(encryptedPassword);

        if (userDTO.getName() != null) {
            newUser.setName(userDTO.getName());
        }
        if (userDTO.getPhoneNumber() != null) {
            newUser.setPhoneNumber(userDTO.getPhoneNumber());
        }
        // config image url
        if (userDTO.getAvatar() != null) {
            newUser.setAvatar(userDTO.getAvatar());
        }

        // new user is not active
        newUser.setStatus(0);



        // Set<Role> roles = new HashSet<>();
        Role role = roleRepository.findById(RoleKeys.USER)
                .orElseThrow(() -> new ResourceNotFoundException(MessageKeys.ROLE_NOT_FOUND));

        newUser.setRole(role);
        userRepository.save(newUser);
        log.debug("Created Information for User: {}", newUser);

        //tao activate key & save vao redis
        String activateKey = RandomUtil.generateActivationKey();
        redisTokenService.saveActionKey(newUser.getEmail(), activateKey, ActionType.ACTIVATED_ACCOUNT);

        //ban su kien sang kafka de Worker gui email
        NotificationEvent event = NotificationEvent.builder()
                .email(newUser.getEmail())
                .type(ActionType.ACTIVATED_ACCOUNT)
                .subject("Activate account!")
                .params(Map.of("key", activateKey))
                .build();

        kafkaProducerService.sendNotification(event);
        return newUser;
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
        String storedCode = redisTokenService.getValidActionCode(email, ActionType.ACTIVATED_ACCOUNT);

        //kiem tra tinh hop le
        if (storedCode == null || !storedCode.equals(key)) {
            log.warn("Mã kích hoạt không hợp lệ hoặc hết hạn: {}", email);
            throw new AppException(ErrorCode.INVALID_KEY);
        }

        //hop le & cap nhat status
        currentUser.setStatus(1);
        userRepository.save(currentUser);

        //xoa key trong redis
        redisTokenService.deleteValidationCode(email, ActionType.ACTIVATED_ACCOUNT);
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
        redisTokenService.saveActionKey(email, newActivationKey, ActionType.ACTIVATED_ACCOUNT);

        //ban su kien sang kafka de Worker gui email
        NotificationEvent event = NotificationEvent.builder()
                .email(user.getEmail())
                .subject("Gửi lại mã kích hoạt tài khoản")
                .type(ActionType.ACTIVATED_ACCOUNT)
                .params(Map.of("key", newActivationKey))
                .build();

        kafkaProducerService.sendNotification(event);

        log.info("Đã gửi lại email kích hoạt cho: {}", email);
    }

    @Override
    public LoginResponse login(String email, String password, String deviceId) {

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

        // 2. De UserSession xu ly check so luong session user & tao Token
        TokenDTO tokenDTO = userSessionService.updatedSessionAndCreateToken(user, deviceId, authentication);

        return LoginResponse.builder()
                .accessToken(tokenDTO.getAccessToken())
                .refreshToken(tokenDTO.getRefreshToken())
//                .user(new UserInfoDTO(user))
                .build();
    }

    @Override
    public LoginResponse refreshToken(String refreshToken) {
        //uy quyen cho userSessionService
        return userSessionService.refreshToken(refreshToken);
    }

//    @Override
//    public Optional<User> forgetPassword(String email) {
//        return userRepository
//                .findByEmail(email)
//                .filter(user -> user.getStatus() != 0)
//                .map(user -> {
//                    user.setResetKey(RandomUtil.generateResetKey());
//                    user.setResetDate(Instant.now());
//                    return user;
//                });
//    }

//    @Override
//    public Optional<User> resetPassword(String newPassword, String key) {
//        log.debug("Reset user password for reset key {}", key);
//        return userRepository
//                .findOneByResetKey(key)
//                .filter(user -> user.getResetDate().isAfter(Instant.now().minus(1, ChronoUnit.DAYS)))
//                .map(user -> {
//                    user.setPassword(passwordEncoder.encode(newPassword));
//                    user.setResetKey(null);
//                    user.setResetDate(null);
//                    return user;
//                });
//    }

    @Override
    public void logout() {
        //lay jwt tu Security Context
        String token = SecurityUtils.getCurrentUserJWT()
                .orElseThrow(() -> new AppException(ErrorCode.INVALID_TOKEN));

        //day xu ly cho userSessionService
        userSessionService.deleteSessionByToken(token);


    }

    private boolean removeNonActivatedUser(User existingUser) {
        if (existingUser.getStatus() != 0) {
            return false;
        }
        userRepository.delete(existingUser);
        userRepository.flush();
        return true;
    }


    @Transactional(readOnly = true)
    public Optional<User> getUserWithAuthorities() {
        return SecurityUtils.getCurrentUserLogin().flatMap(userRepository::findByEmail);
    }

//    @Transactional(readOnly = true)
//    public Optional<User> getUserWithAuthoritiesByEmail(String email) {
//        return userRepository.findByEmail(email);
//    }
}
