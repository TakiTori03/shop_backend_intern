package com.shop.apiservice.repository;

import com.shop.apiservice.entity.Token;
import com.shop.apiservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TokenRepository extends JpaRepository<Token, Long> {
    Optional<Token> findByToken(String token);
    List<Token> findByUser(User user);
    Optional<Token> findByRefreshToken(String refreshToken);
}
