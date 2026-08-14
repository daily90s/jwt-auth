package org.example.jwtauth.aiChat.dto;

/**
 * AI 채팅 메시지 응답 DTO
 *
 * Entity인 ChatMessage를 그대로 React에 반환하지 않고
 * 필요한 데이터만 전달하기 위한 DTO이다.
 */
public class ChatMessageResponse {

    /**
     * 메시지 ID
     */
    private Long id;

    /**
     * 메시지 역할
     *
     * USER
     * ASSISTANT
     */
    private String role;

    /**
     * 실제 메시지 내용
     */
    private String content;

    /**
     * 기본 생성자
     */
    public ChatMessageResponse() {
    }

    /**
     * 생성자
     */
    public ChatMessageResponse(
            Long id,
            String role,
            String content
    ) {

        this.id = id;

        this.role = role;

        this.content = content;
    }

    /**
     * Getter
     */
    public Long getId() {
        return id;
    }

    /**
     * Getter
     */
    public String getRole() {
        return role;
    }

    /**
     * Getter
     */
    public String getContent() {
        return content;
    }
}