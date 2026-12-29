package com.exam.common.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

public class JwtAuthFilter extends OncePerRequestFilter {
    public static final String INTERNAL_KEY_HEADER = "X-Internal-Service-Key";

    private final JwtUtil jwtUtil;
    private final String internalServiceKey;

    public JwtAuthFilter(JwtUtil jwtUtil, String internalServiceKey) {
        this.jwtUtil = jwtUtil;
        this.internalServiceKey = internalServiceKey;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        // 1. Internal service-to-service key check
        String providedKey = request.getHeader(INTERNAL_KEY_HEADER);
        if (internalServiceKey != null && !internalServiceKey.isBlank()
                && internalServiceKey.equals(providedKey)) {
            UserPrincipal internalPrincipal = new UserPrincipal(0L, "internal@system", "Internal Service", "ROLE_INTERNAL");
            var auth = new UsernamePasswordAuthenticationToken(
                    internalPrincipal,
                    null,
                    List.of(new SimpleGrantedAuthority("ROLE_INTERNAL"))
            );
            SecurityContextHolder.getContext().setAuthentication(auth);
            filterChain.doFilter(request, response);
            return;
        }

        // 2. Bearer JWT check
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7).trim();
            if (jwtUtil.isValid(token)) {
                UserPrincipal principal = jwtUtil.parseToken(token);
                var auth = new UsernamePasswordAuthenticationToken(
                        principal,
                        null,
                        List.of(new SimpleGrantedAuthority(principal.role()))
                );
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        }

        filterChain.doFilter(request, response);
    }
}
