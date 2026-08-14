package org.example.jwtauth.jwt;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * JWT 인증 필터
 *
 * 모든 요청마다 실행되며
 * Authorization 헤더의 JWT를 검사한다.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    // JWT 유틸
    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        // Authorization 헤더 읽기
        String authHeader = request.getHeader("Authorization");

        // Bearer 토큰인지 확인
        if (authHeader != null && authHeader.startsWith("Bearer ")) {

            // "Bearer " 제거
            String token = authHeader.substring(7);

            // JWT에서 이메일 추출
            String email = jwtUtil.getEmail(token);

            // JWT에서 권한 추출
            String role = jwtUtil.getRole(token);

            System.out.println("=================================");
            System.out.println("JWT email = " + email);
            System.out.println("JWT role = " + role);
            System.out.println("=================================");

            // Spring Security 인증 객체 생성
            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(
                            email,
                            null,
                            List.of(
                                    new SimpleGrantedAuthority("ROLE_" + role)
                            )
                    );

            // 인증 정보 저장
            SecurityContextHolder.getContext()
                    .setAuthentication(authentication);
        }

        // 다음 필터로 이동
        filterChain.doFilter(request, response);
    }
}