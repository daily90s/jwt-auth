package org.example.jwtauth.member.repository;

import org.example.jwtauth.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Member 엔티티를 DB와 연결하는 Repository
 *
 * JpaRepository를 상속하면 기본 CRUD 기능을 자동으로 사용할 수 있다.
 *
 * 제공되는 기본 메서드
 * - save()
 * - findById()
 * - findAll()
 * - delete()
 * - existsById()
 */
public interface MemberRepository extends JpaRepository<Member, Long> {

    /**
     * 이메일로 회원 조회
     *
     * 로그인 및 회원가입(중복 검사)에서 사용
     */
    Optional<Member> findByEmail(String email);

}