package org.example.jwtauth.aiChat.repository;

import org.example.jwtauth.entity.Chat;
import org.example.jwtauth.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * AI 대화방 Repository
 *
 * Chat Entity를 DB에서 조회/저장하는 역할
 */
public interface ChatRepository extends JpaRepository<Chat, Long> {

    /**
     * 특정 회원의 대화방 목록 조회
     *
     * 로그인한 회원이 자신의 대화방만 볼 수 있도록 한다.
     *
     * updatedAt 기준으로 최신 대화방부터 조회
     */
    List<Chat> findByMemberOrderByUpdatedAtDesc(Member member);

    /**
     * 특정 회원의 특정 대화방 조회
     *
     * 중요:
     * 단순히 chatId만 조회하면
     * 다른 사용자의 대화방에도 접근할 수 있다.
     *
     * 그래서 Member까지 같이 조건으로 검사한다.
     */
    Optional<Chat> findByIdAndMember(Long id, Member member);
}