package org.example.jwtauth.aiChat.controller;

import jakarta.validation.Valid;
import org.example.jwtauth.aiChat.dto.ChatMessageResponse;
import org.example.jwtauth.aiChat.dto.ChatRequest;
import org.example.jwtauth.aiChat.dto.ChatResponse;
import org.example.jwtauth.aiChat.service.ChatService;
import org.example.jwtauth.entity.Chat;
import org.example.jwtauth.entity.ChatMessage;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * AI 채팅 Controller
 *
 * 담당 기능
 *
 * 1. AI 질문
 * 2. 이전 대화 이어가기
 * 3. 내 대화방 목록 조회
 * 4. 대화방 메시지 조회
 */
@RestController
@RequestMapping("/api/chat")
public class ChatController {

    /**
     * AI 채팅 Service
     */
    private final ChatService chatService;

    /**
     * 생성자 주입
     */
    public ChatController(
            ChatService chatService
    ) {

        this.chatService = chatService;
    }


    /**
     * =============================================================
     * AI에게 질문
     * =============================================================
     *
     * POST /api/chat
     *
     * 새로운 대화:
     *
     * {
     *     "chatId": null,
     *     "message": "자바가 뭐야?"
     * }
     *
     * 응답:
     *
     * {
     *     "chatId": 1,
     *     "answer": "자바는..."
     * }
     *
     *
     * 기존 대화 이어가기:
     *
     * {
     *     "chatId": 1,
     *     "message": "아까 설명한 부분을 더 자세히 알려줘"
     * }
     */
    @PostMapping
    public ResponseEntity<ChatResponse> chat(
            @Valid @RequestBody ChatRequest request,
            Authentication authentication
    ) {

        /*
         * JWT에서 이메일 가져오기
         *
         * JwtAuthenticationFilter에서
         * authentication.getName()에
         * 이메일을 넣어주고 있다.
         */
        String email =
                authentication.getName();


        /*
         * AI 채팅 실행
         *
         * request
         * → 질문 + chatId
         *
         * email
         * → 현재 로그인한 회원
         */
        ChatResponse response =
                chatService.chat(
                        request,
                        email
                );


        /*
         * React에 응답
         */
        return ResponseEntity.ok(response);
    }


    /**
     * =============================================================
     * 내 대화방 목록 조회
     * =============================================================
     *
     * GET /api/chat
     *
     * 로그인한 사용자의 대화방만 조회한다.
     */
    @GetMapping
    public ResponseEntity<List<Chat>> getMyChats(
            Authentication authentication
    ) {

        /*
         * JWT에서 이메일 가져오기
         */
        String email =
                authentication.getName();


        /*
         * 내 대화방 목록 조회
         */
        return ResponseEntity.ok(
                chatService.getMyChats(email)
        );
    }


    /**
     * =============================================================
     * 특정 대화방의 메시지 조회
     * =============================================================
     *
     * GET /api/chat/{chatId}/messages
     *
     * 예:
     *
     * GET /api/chat/1/messages
     */
    @GetMapping("/{chatId}/messages")
    public ResponseEntity<List<ChatMessageResponse>> getMessages(
            @PathVariable Long chatId,
            Authentication authentication
    ) {

        /*
         * JWT에서 이메일 가져오기
         */
        String email =
                authentication.getName();


        /*
         * 해당 대화방의 메시지 조회
         *
         * Service에서
         * 현재 회원의 대화방인지도 확인한다.
         */
        return ResponseEntity.ok(
                chatService.getMessages(
                        chatId,
                        email
                )
        );
    }

    /**
     * =============================================================
     * 대화방 삭제
     * =============================================================
     *
     * DELETE /api/chat/{chatId}
     *
     * 현재 로그인한 사용자의 대화방만 삭제한다.
     */
    @DeleteMapping("/{chatId}")
    public ResponseEntity<Void> deleteChat(
            @PathVariable Long chatId,
            Authentication authentication
    ) {

        /*
         * JWT에서 이메일 가져오기
         */
        String email =
                authentication.getName();

        /*
         * 대화방 삭제 요청
         */
        chatService.deleteChat(
                chatId,
                email
        );

        /*
         * 삭제 성공
         *
         * 응답 내용은 필요 없으므로
         * 204 No Content 반환
         */
        return ResponseEntity.noContent().build();
    }
}