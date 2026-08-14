package org.example.jwtauth.member.controller;

import org.example.jwtauth.member.dto.MemberResponse;
import org.example.jwtauth.member.service.MemberService;
import org.example.jwtauth.security.util.SecurityUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 회원 관련 요청 처리
 *
 * 역할
 * 1. 요청 받기
 * 2. Service 호출
 * 3. 응답 반환
 */
@RestController
@RequestMapping("/api/member")
public class MemberController {

    /**
     * 회원 서비스
     */
    private final MemberService memberService;

    /**
     * 생성자 주입
     */
    public MemberController(MemberService memberService) {

        this.memberService = memberService;

    }

    /**
     * 내 정보 조회
     *
     * GET /api/member/me
     */
    @GetMapping("/me")
    public ResponseEntity<MemberResponse> me() {

        return ResponseEntity.ok(

                memberService.getMyInfo(
                        SecurityUtil.getCurrentUserEmail()
                )

        );

    }

}