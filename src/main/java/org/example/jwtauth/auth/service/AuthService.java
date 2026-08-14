package org.example.jwtauth.auth.service;

import org.example.jwtauth.auth.dto.LoginRequest;
import org.example.jwtauth.auth.dto.LoginResponse;
import org.example.jwtauth.auth.dto.SignupRequest;
import org.example.jwtauth.entity.Member;
import org.example.jwtauth.exception.DuplicateEmailException;
import org.example.jwtauth.exception.InvalidPasswordException;
import org.example.jwtauth.exception.MemberNotFoundException;
import org.example.jwtauth.jwt.JwtUtil;
import org.example.jwtauth.member.repository.MemberRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 인증 관련 비즈니스 로직
 *
 * 역할
 * 1. 회원가입
 * 2. 로그인
 * 3. JWT 생성
 */
@Service
public class AuthService {

    /**
     * 회원 Repository
     */
    private final MemberRepository memberRepository;

    /**
     * 비밀번호 암호화
     */
    private final PasswordEncoder passwordEncoder;

    /**
     * JWT 생성
     */
    private final JwtUtil jwtUtil;

    /**
     * 생성자 주입
     */
    public AuthService(
            MemberRepository memberRepository,
            PasswordEncoder passwordEncoder,
            JwtUtil jwtUtil
    ) {

        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;

    }

    /**
     * 회원가입
     *
     * 처리 순서
     * 1. 이메일 중복 검사
     * 2. 비밀번호 암호화
     * 3. Member 생성
     * 4. DB 저장
     */
    public void signup(SignupRequest request) {

        // 이메일 중복 검사
        if (memberRepository.findByEmail(request.getEmail()).isPresent()) {

            throw new DuplicateEmailException(
                    "이미 사용 중인 이메일입니다."
            );

        }

        // 회원 생성
        Member member = new Member(

                request.getEmail(),

                passwordEncoder.encode(
                        request.getPassword()
                ),

                request.getName()

        );

        // 저장
        memberRepository.save(member);

    }

    /**
     * 로그인
     *
     * 처리 순서
     * 1. 이메일 조회
     * 2. 비밀번호 검증
     * 3. JWT 생성
     * 4. Token 반환
     */
    public LoginResponse login(LoginRequest request) {

        // 이메일 조회
        Member member = memberRepository.findByEmail(
                        request.getEmail()
                )
                .orElseThrow(() ->
                        new MemberNotFoundException(
                                "사용자를 찾을 수 없습니다."
                        )
                );

        // 비밀번호 검증
        if (!passwordEncoder.matches(

                request.getPassword(),

                member.getPassword()

        )) {

            throw new InvalidPasswordException(
                    "비밀번호가 일치하지 않습니다."
            );

        }

        // JWT 생성
        String token = jwtUtil.createToken(

                member.getEmail(),

                member.getRole().name()

        );

        // 토큰 반환
        return new LoginResponse(token);

    }

}