package com.shop.apiservice.service.impl;

import com.shop.apiservice.common.constant.MessageKeys;
import com.shop.apiservice.common.constant.RoleKeys;
import com.shop.apiservice.component.JwtTokenUtil;
import com.shop.apiservice.dto.auth.UserInfoDTO;
import com.shop.apiservice.entity.Role;
import com.shop.apiservice.entity.Token;
import com.shop.apiservice.entity.User;
import com.shop.apiservice.exception.AppException;
import com.shop.apiservice.exception.ErrorCode;
import com.shop.apiservice.exception.payload.ResourceNotFoundException;
import com.shop.apiservice.repository.RoleRepository;
import com.shop.apiservice.repository.UserRepository;
import com.shop.apiservice.security.SecurityUtils;
import com.shop.apiservice.service.AuthService;
import com.shop.apiservice.service.TokenService;
import com.shop.apiservice.util.RandomUtil;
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

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuthServiceImpl implements AuthService {
    private final UserRepository  userRepository;
    private final RoleRepository roleRepository;
    private final JwtTokenUtil jwtTokenUtil;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManagerBuilder authenticationManagerBuilder;
    private final TokenService tokenService;

    @Override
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

        // new user gets registration key
        newUser.setActivationKey(RandomUtil.generateActivationKey());

        // Set<Role> roles = new HashSet<>();
        Role role = roleRepository.findById(RoleKeys.USER)
                .orElseThrow(() -> new ResourceNotFoundException(MessageKeys.ROLE_NOT_FOUND));

        newUser.setRole(role);
        userRepository.save(newUser);

        log.debug("Created Information for User: {}", newUser);
        return newUser;
    }

    @Override
    public Optional<User> activateRegistration(String key) {
        log.debug("Activating user for activation key {}", key);
        return userRepository
                .findByActivationKey(key)
                .map(user -> {
                    // activate given user for the registration key.
                    user.setStatus(1);
                    user.setActivationKey(null);
                    log.debug("Activated user: {}", user);
                    return user;
                });
    }

    @Override
    public Token login(String email, String password) {
        return checkAndAddToken(email, password);
    }

    @Override
    public Token refreshToken(String refreshToken) {
        // xac thuc refresh token
        Token token = tokenService.verifyRefreshToken(refreshToken);

        // lay user
        User user = token.getUser();

        // xoa token cu
        tokenService.deleteTokenWithToken(token);

        // tao token moi cung voi refresh token moi
        Token newToken = createTokenAndSaveForRefresh(user);

        return newToken;
    }

    @Override
    public Optional<User> forgetPassword(String email) {
        return userRepository
                .findByEmail(email)
                .filter(user -> user.getStatus() != 0)
                .map(user -> {
                    user.setResetKey(RandomUtil.generateResetKey());
                    user.setResetDate(Instant.now());
                    return user;
                });
    }

    @Override
    public Optional<User> resetPassword(String newPassword, String key) {
        log.debug("Reset user password for reset key {}", key);
        return userRepository
                .findOneByResetKey(key)
                .filter(user -> user.getResetDate().isAfter(Instant.now().minus(1, ChronoUnit.DAYS)))
                .map(user -> {
                    user.setPassword(passwordEncoder.encode(newPassword));
                    user.setResetKey(null);
                    user.setResetDate(null);
                    return user;
                });
    }

    @Override
    public void logout(String jwt) {
        tokenService.deleteTokenWithJwt(jwt);
    }

    public Token createTokenAndSaveForRefresh(User user) {
        String token = jwtTokenUtil.createJwtFromUser(user);
        return tokenService.addTokenEndRefreshToken(user, token);

    }


    private boolean removeNonActivatedUser(User existingUser) {
        if (existingUser.getStatus() != 0) {
            return false;
        }
        userRepository.delete(existingUser);
        userRepository.flush();
        return true;
    }

    // kiem tra exist email, authenticated , create accesstoken, refreshtoken, save
    public Token checkAndAddToken(String email, String password) {

        // exists by user
        User user = getUserWithAuthoritiesByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException(MessageKeys.USER_NOT_FOUND));

        String token;
        try {
            UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(email,
                    password);

            Authentication authentication = authenticationManagerBuilder.getObject().authenticate(authenticationToken);

            SecurityContextHolder.getContext().setAuthentication(authentication);
            token = jwtTokenUtil.createJwt(authentication);
        } catch (BadCredentialsException e) {
            throw new AppException(ErrorCode.EMAIL_PASSWORD_NOT_MATCH);
        }

        return tokenService.addTokenEndRefreshToken(user, token);
    }

//    public Token createTokenAndSaveForRefresh(User user) {
//        String token = jwtTokenUtil.createJwtFromUser(user);
//        return verificationTokenService.addTokenEndRefreshToken(user, token);
//
//    }

    @Transactional(readOnly = true)
    public Optional<User> getUserWithAuthorities() {
        return SecurityUtils.getCurrentUserLogin().flatMap(userRepository::findByEmail);
    }

    @Transactional(readOnly = true)
    public Optional<User> getUserWithAuthoritiesByEmail(String email) {
        return userRepository.findByEmail(email);
    }
}
