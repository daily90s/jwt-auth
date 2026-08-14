package org.example.jwtauth.jwt;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 생성 및 조회를 담당하는 클래스
 *
 * 기능
 * 1. JWT 생성
 * 2. 이메일 추출
 * 3. 권한(Role) 추출
 */
@Component
public class JwtUtil {

    /**
     * JWT 서명에 사용할 비밀키
     *
     * 실제 운영에서는 application.yml 또는
     * application.properties에서 관리한다.
     */
    private final String SECRET_KEY =
            "my-secret-key-my-secret-key-my-secret-key";

    /**
     * SecretKey 생성
     */
    private final SecretKey key = Keys.hmacShaKeyFor(
            SECRET_KEY.getBytes(StandardCharsets.UTF_8)
    );

    /**
     * JWT 생성
     *
     * 저장 정보
     * - 이메일(subject)
     * - 권한(role)
     * - 발급시간
     * - 만료시간(1시간)
     */
    public String createToken(
            String email,
            String role
    ) {

        return Jwts.builder()
                .subject(email)
                .claim("role", role)
                .issuedAt(new Date())
                .expiration(
                        new Date(System.currentTimeMillis() + 1000 * 60 * 60)
                )
                .signWith(key)
                .compact();
    }

    /**
     * JWT에서 이메일 추출
     */
    public String getEmail(String token) {

        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    /**
     * JWT에서 권한(Role) 추출
     */
    public String getRole(String token) {

        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload()
                .get("role", String.class);
    }
}