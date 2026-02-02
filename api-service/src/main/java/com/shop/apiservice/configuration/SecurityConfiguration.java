package com.shop.apiservice.configuration;

import com.shop.apiservice.security.CustomAccessDeniedHandler;
import com.shop.apiservice.security.JwtAuthenticationEntryPoint;
import com.shop.shopcommon.constant.AppConstants;
import com.shop.shopcommon.constant.RoleKeys;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import static com.shop.shopcommon.constant.AppConstants.PUBLIC_API_PATH;

@Configuration
@EnableMethodSecurity()
public class SecurityConfiguration {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(AbstractHttpConfigurer::disable) // Enable CORS
                .authorizeHttpRequests(request -> request
                        .requestMatchers(PUBLIC_API_PATH).permitAll()
                        .requestMatchers(HttpMethod.GET, String.format("%s/auth/registration/confirm/**",
                                        AppConstants.BACKEND_PREFIX),
                                String.format("%s/reviews",
                                        AppConstants.BACKEND_PREFIX),
                                String.format("%s/brands",
                                        AppConstants.BACKEND_PREFIX),
                                String.format("%s/categories",
                                        AppConstants.BACKEND_PREFIX)
                        ).permitAll()
                        .requestMatchers(HttpMethod.POST,
                                String.format("%s/auth/registration", AppConstants.BACKEND_PREFIX),
                                String.format("%s/auth/registration/resend", AppConstants.BACKEND_PREFIX),
                                String.format("%s/auth/login", AppConstants.BACKEND_PREFIX),
                                String.format("%s/auth/refresh-token", AppConstants.BACKEND_PREFIX),
                                String.format("%s/auth/forgot-password",
                                        AppConstants.BACKEND_PREFIX))

                        .permitAll()
                        .requestMatchers(HttpMethod.PUT,
                                String.format("%s/auth/reset-password/**",
                                        AppConstants.BACKEND_PREFIX))
                        .permitAll()

                        .requestMatchers(AppConstants.ADMIN_API_PATH)
                        .hasAuthority(RoleKeys.ADMIN)

                        .requestMatchers(AppConstants.CLIENT_API_PATH)
                        .hasAuthority(RoleKeys.USER)

                        .anyRequest().authenticated())
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .oauth2ResourceServer(oauth2 -> oauth2

                        .authenticationEntryPoint(new JwtAuthenticationEntryPoint())
                        .accessDeniedHandler(new CustomAccessDeniedHandler())
                        .jwt(Customizer.withDefaults()));

        // http.securityMatcher(String.valueOf(EndpointRequest.toAnyEndpoint()));
        return http.build();
    }

//    @Bean
//    @Order(1)
//    public SecurityFilterChain publicFilterChain(HttpSecurity http) throws Exception {
//
//        http
//                .securityMatcher(PUBLIC_API_PATH)
//                .csrf(AbstractHttpConfigurer::disable)
//                .cors(AbstractHttpConfigurer::disable)
//                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());
//        return http.build();
//    }
//
//    @Bean
//    @Order(2)
//    public SecurityFilterChain securedFilterChain(HttpSecurity http) throws Exception {
//        http
//                .securityMatcher(AppConstants.BACKEND_PREFIX + "/**")
//                .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
//                .oauth2ResourceServer(oauth2 -> oauth2
//                        .authenticationEntryPoint(new JwtAuthenticationEntryPoint())
//                        .accessDeniedHandler(new CustomAccessDeniedHandler())
//                        .jwt(Customizer.withDefaults()));
//        return http.build();
//    }
}
