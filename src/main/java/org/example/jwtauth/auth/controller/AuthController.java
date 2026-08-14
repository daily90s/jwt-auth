package org.example.jwtauth.auth.controller;

import org.example.jwtauth.auth.dto.LoginRequest;
import org.example.jwtauth.auth.dto.LoginResponse;
import org.example.jwtauth.auth.dto.SignupRequest;
import org.example.jwtauth.auth.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 인증(회원가입, 로그인) 요청 처리
 *
 * 역할
 * 1. 요청 받기
 * 2. Service 호출
 * 3. 결과 반환
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    /**
     * 인증 비즈니스 로직
     */
    private final AuthService authService;

    public AuthController(AuthService authService) {

        this.authService = authService;

    }

    /**
     * 회원가입
     */
    @PostMapping("/signup")
    public ResponseEntity<String> signup(
            @RequestBody SignupRequest request
    ) {

        authService.signup(request);

        return ResponseEntity.ok("회원가입 성공");

    }

    /**
     * 로그인
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(
            @RequestBody LoginRequest request
    ) {

        return ResponseEntity.ok(
                authService.login(request)
        );

    }

}