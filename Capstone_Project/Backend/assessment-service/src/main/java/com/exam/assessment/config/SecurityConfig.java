package com.exam.assessment.config;

import com.exam.common.security.JwtAuthFilter;
import com.exam.common.security.JwtUtil;
import com.exam.common.security.SecurityUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.List;

@Configuration
public class SecurityConfig {

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.expiration-ms}")
    private long jwtExpirationMs;

    @Value("${app.internal-service-key}")
    private String internalServiceKey;

    @Bean
    public JwtUtil jwtUtil() {
        return new JwtUtil(jwtSecret, jwtExpirationMs);
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtUtil jwtUtil) throws Exception {
        JwtAuthFilter jwtFilter = new JwtAuthFilter(jwtUtil, internalServiceKey);
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(c -> c.configurationSource(SecurityUtils.defaultCorsSource(List.of("http://localhost:*", "http://127.0.0.1:*"))))
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint(SecurityUtils.jsonUnauthorizedEntryPoint())
                        .accessDeniedHandler(SecurityUtils.jsonForbiddenHandler()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/actuator/**", "/api/attempts/v3/api-docs/**",
                                "/api/attempts/swagger-ui/**", "/api/attempts/swagger-ui.html").permitAll()
                        .requestMatchers("/api/attempts/internal/**").hasRole("INTERNAL")
                        .requestMatchers("/api/attempts/exam/**").hasAnyRole("FACULTY", "ADMIN")
                        .requestMatchers("/api/attempts/start/**", "/api/attempts/my").hasRole("STUDENT")
                        .requestMatchers("/api/attempts/**").authenticated()
                        .anyRequest().authenticated())
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
