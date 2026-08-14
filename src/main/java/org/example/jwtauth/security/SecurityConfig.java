package org.example.jwtauth.security;

import org.example.jwtauth.jwt.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Spring Security 설정
 *
 * 담당 기능
 * 1. URL 접근 권한 설정
 * 2. JWT 필터 등록
 * 3. PasswordEncoder Bean 등록
 */
@Configuration
public class SecurityConfig {

    /**
     * JWT 인증 필터
     */
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    /**
     * 생성자 주입
     */
    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    /**
     * Spring Security 설정
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        System.out.println("SecurityConfig 적용됨");

        http

                // CORS 허용
                .cors(cors -> {})

                // REST API이므로 CSRF 비활성화
                .csrf(csrf -> csrf.disable())

                // URL 권한 설정
                .authorizeHttpRequests(auth -> auth

                        // 회원가입, 로그인은 누구나 접근 가능
                        .requestMatchers(
                                "/api/auth/signup",
                                "/api/auth/login"
                        ).permitAll()

                        // 관리자 권한
                        .requestMatchers("/api/admin/**")
                        .hasRole("ADMIN")

                        // 일반 회원 권한
                        .requestMatchers("/api/member/**")
                        .hasRole("USER")

                        // 날씨 API는 일단 인증 없이 테스트
                        .requestMatchers("/api/weather/**").permitAll()

                        // 그 외 요청은 로그인 필요
                        .anyRequest().authenticated()
                )

                // UsernamePasswordAuthenticationFilter 전에
                // JWT 필터를 먼저 실행
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    /**
     * BCrypt 암호화 객체 등록
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}