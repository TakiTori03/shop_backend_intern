package com.shop.apiservice.configuration;



import com.shop.apiservice.security.CustomAccessDeniedHandler;
import com.shop.apiservice.security.JwtAuthenticationEntryPoint;
import org.springframework.beans.factory.annotation.Value;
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

import static com.shop.apiservice.common.constant.AppConstant.PUBLIC_API_PATH;

@Configuration
@EnableMethodSecurity(securedEnabled = true)
public class SecurityConfiguration {
    @Value("${api.prefix}")
    private String apiPrefix;

    @Value("${domain.protocol}")
    private String domainProtocol;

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
                        .requestMatchers(HttpMethod.POST,
                                String.format("%s/auth/registration", apiPrefix),
                                String.format("%s/auth/registration/confirm/**",
                                        apiPrefix),
                                String.format("%s/auth/login", apiPrefix),
                                String.format("%s/auth/refresh-token", apiPrefix),
                                String.format("%s/auth/forgot-password",
                                        apiPrefix))

                        .permitAll()
                        .requestMatchers(HttpMethod.PUT,
                                String.format("%s/auth/reset-password/**",
                                        apiPrefix))
                        .permitAll()

                        // .requestMatchers(AppConstants.ADMIN_API_PATHS)
                        // .hasAuthority(RoleKeys.ADMIN)

                        // .requestMatchers(AppConstants.CLIENT_API_PATHS)
                        // .hasAuthority(RoleKeys.USER)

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
}
