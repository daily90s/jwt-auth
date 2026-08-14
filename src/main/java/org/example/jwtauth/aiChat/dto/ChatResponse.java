package org.example.jwtauth.aiChat.dto;

/**
 * AI 채팅 응답 DTO
 *
 * Spring → React로 전달되는 데이터
 *
 * 예:
 *
 * {
 *     "chatId": 1,
 *     "answer": "자바는 객체지향 프로그래밍 언어입니다."
 * }
 */
public class ChatResponse {

    /**
     * 현재 대화방 ID
     *
     * 새 대화가 생성되면 생성된 ID가 들어간다.
     */
    private Long chatId;

    /**
     * Gemini가 생성한 답변
     */
    private String answer;

    /**
     * 기본 생성자
     */
    public ChatResponse() {
    }

    /**
     * 생성자
     */
    public ChatResponse(
            Long chatId,
            String answer
    ) {

        this.chatId = chatId;
        this.answer = answer;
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
     * answer Getter
     */
    public String getAnswer() {

        return answer;
    }

    /**
     * answer Setter
     */
    public void setAnswer(String answer) {

        this.answer = answer;
    }
}