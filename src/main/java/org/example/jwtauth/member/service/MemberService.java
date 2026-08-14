package org.example.jwtauth.member.service;

import org.example.jwtauth.entity.Member;
import org.example.jwtauth.exception.MemberNotFoundException;
import org.example.jwtauth.member.dto.MemberResponse;
import org.example.jwtauth.member.repository.MemberRepository;
import org.springframework.stereotype.Service;

/**
 * 회원 관련 비즈니스 로직
 *
 * 역할
 * 1. 내 정보 조회
 * 2. 회원 조회
 * 3. 회원 수정(추후)
 * 4. 회원 탈퇴(추후)
 */
@Service
public class MemberService {

    /**
     * 회원 Repository
     */
    private final MemberRepository memberRepository;

    /**
     * 생성자 주입
     */
    public MemberService(
            MemberRepository memberRepository
    ) {
        this.memberRepository = memberRepository;
    }

    /**
     * 이메일로 회원 조회
     */
    public Member findMember(String email) {

        return memberRepository.findByEmail(email)
                .orElseThrow(() ->
                        new MemberNotFoundException(
                                "회원을 찾을 수 없습니다."
                        )
                );

    }

    /**
     * 로그인한 회원 정보 조회
     */
    public MemberResponse getMyInfo(String email) {

        Member member = findMember(email);

        return new MemberResponse(
                member.getEmail(),
                member.getRole().name()
        );

    }

}