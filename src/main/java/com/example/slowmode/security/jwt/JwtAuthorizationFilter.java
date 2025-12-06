package com.example.slowmode.security.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;


@Log4j2
@Component
public class JwtAuthorizationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtProvider jwtProvider;

    private static final String AUTH_PATH = "/api/authentication";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        System.out.println("jwtProvider is null? " + (jwtProvider == null));

        String uri = request.getRequestURI();   // ★ KEY POINT ★
        String method = request.getMethod();

        System.out.println("🔥 FILTER CHECK :: " + method + " | " + uri);

        // ⭐ 로그인/회원가입 요청은 무조건 제외
        if (uri.startsWith(AUTH_PATH)) {
            System.out.println("➡ JWT FILTER SKIPPED :: AUTH PATH");
            filterChain.doFilter(request, response);
            return;
        }

        // ⭐ OPTIONS 요청 제외 (CORS)
        if ("OPTIONS".equalsIgnoreCase(method)) {
            System.out.println("➡ JWT FILTER SKIPPED :: OPTIONS");
            filterChain.doFilter(request, response);
            return;
        }

        // ⭐ 정상적인 JWT 인증 진행
        Authentication authentication = jwtProvider.getAuthentication(request);

        if (authentication != null && jwtProvider.isTokenValid(request)) {
            SecurityContextHolder.getContext().setAuthentication(authentication);
        }

        filterChain.doFilter(request, response);
    }

}