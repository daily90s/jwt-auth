package org.example.jwtauth.aiChat.dto;

/**
 * AI 채팅 요청 DTO
 *
 * React → Spring으로 전달되는 데이터
 *
 * 새로운 대화:
 *
 * {
 *     "chatId": null,
 *     "message": "자바가 뭐야?"
 * }
 *
 * 기존 대화 이어가기:
 *
 * {
 *     "chatId": 1,
 *     "message": "아까 설명한 부분을 더 자세히 알려줘"
 * }
 */
public class ChatRequest {

    /**
     * 기존 대화방 ID
     *
     * null이면 새로운 대화방을 만든다.
     */
    private Long chatId;

    /**
     * 사용자가 입력한 질문
     */
    private String message;

    /**
     * 기본 생성자
     *
     * JSON → Java 객체 변환을 위해 필요하다.
     */
    public ChatRequest() {
    }

    /**
     * 생성자
     */
    public ChatRequest(Long chatId, String message) {

        this.chatId = chatId;
        this.message = message;
    }

    /**
     * chatId Getter
     */
    public Long getChatId() {

        return chatId;
    }

    /**
     * chatId Setter
     */
    public void setChatId(Long chatId) {

        this.chatId = chatId;
    }

    /**
     * message Getter
     */
    public String getMessage() {

        return message;
    }

    /**
     * message Setter
     */
    public void setMessage(String message) {

        this.message = message;
    }
}