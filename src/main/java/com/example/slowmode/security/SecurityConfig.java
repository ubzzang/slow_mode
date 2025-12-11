package com.example.slowmode.security;

import com.example.slowmode.domain.Role;
import com.example.slowmode.security.jwt.JwtAuthorizationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    private final UserDetailsService userDetailsService;

    @Bean
    public JwtAuthorizationFilter jwtAuthorizationFilter() {
        return new JwtAuthorizationFilter();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(httpSecurityCorsConfig->corsConfigurationSource())
                .sessionManagement((session)->session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(authz -> authz
                        .requestMatchers("/api/authentication/**").permitAll()

                        // 인증된 유저만 조회/수정/삭제 가능
                        .requestMatchers("/api/user/check").permitAll()
                        .requestMatchers("/api/user/me").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/user/password").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/user/delete").authenticated()

                        // 나머지는 필요에 따라 설정
                        .requestMatchers("/api/habit-logs/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/user-habits/reshuffle").permitAll()
                        .requestMatchers("/api/user-habits/**").authenticated()
                        .requestMatchers("/api/month/**").permitAll()
                        .requestMatchers("/api/daily-scores/**").permitAll()
                        .requestMatchers("/api/habits/**").permitAll()
                        .requestMatchers("/api/admin/**").permitAll()

                        .anyRequest().authenticated()
                )

                .addFilterBefore(jwtAuthorizationFilter(),UsernamePasswordAuthenticationFilter.class);


        return http.build();
    }
    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authenticationConfiguration) throws Exception{
        return authenticationConfiguration.getAuthenticationManager();
    }
    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
