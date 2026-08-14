package org.example.jwtauth.aiChat.repository;

import org.example.jwtauth.entity.Chat;
import org.example.jwtauth.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * AI 채팅 메시지 Repository
 *
 * ChatMessage Entity의 DB 작업을 담당한다.
 */
public interface ChatMessageRepository
        extends JpaRepository<ChatMessage, Long> {

    /**
     * 특정 대화방의 메시지를
     * 생성 시간 순서대로 조회한다.
     *
     * 예:
     *
     * USER
     * "자바가 뭐야?"
     *
     * ASSISTANT
     * "자바는..."
     *
     * USER
     * "장점은?"
     *
     * ASSISTANT
     * "..."
     * Gemini에게 이전 대화 내용을 전달할 때 사용한다.
     */
    List<ChatMessage> findByChatOrderByCreatedAtAsc(Chat chat);
}