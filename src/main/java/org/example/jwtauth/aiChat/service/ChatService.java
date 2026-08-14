package org.example.jwtauth.aiChat.service;

import org.example.jwtauth.aiChat.dto.ChatMessageResponse;
import org.example.jwtauth.aiChat.dto.ChatRequest;
import org.example.jwtauth.aiChat.dto.ChatResponse;
import org.example.jwtauth.aiChat.repository.ChatMessageRepository;
import org.example.jwtauth.aiChat.repository.ChatRepository;
import org.example.jwtauth.entity.Chat;
import org.example.jwtauth.entity.ChatMessage;
import org.example.jwtauth.entity.Member;
import org.example.jwtauth.member.repository.MemberRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * AI 채팅 비즈니스 로직
 *
 * 담당 기능
 *
 * 1. 사용자 질문 처리
 * 2. 회원 확인
 * 3. 새로운 대화방 생성
 * 4. 기존 대화방 조회
 * 5. 이전 대화 불러오기
 * 6. Gemini 호출
 * 7. 질문 저장
 * 8. AI 답변 저장
 * 9. 대화방 목록 조회
 * 10. 대화 메시지 조회
 */
@Service
public class ChatService {

    /**
     * Spring AI ChatClient
     *
     * Gemini API 호출 담당
     */
    private final ChatClient chatClient;

    /**
     * 회원 Repository
     *
     * JWT에서 가져온 이메일로
     * 현재 로그인한 회원을 조회한다.
     */
    private final MemberRepository memberRepository;

    /**
     * Chat Repository
     *
     * 대화방 생성 및 조회에 사용한다.
     */
    private final ChatRepository chatRepository;

    /**
     * ChatMessage Repository
     *
     * 대화 메시지를 저장하고 조회한다.
     */
    private final ChatMessageRepository chatMessageRepository;

    /**
     * 생성자 주입
     */
    public ChatService(
            ChatClient.Builder builder,
            MemberRepository memberRepository,
            ChatRepository chatRepository,
            ChatMessageRepository chatMessageRepository
    ) {

        this.chatClient = builder.build();

        this.memberRepository = memberRepository;

        this.chatRepository = chatRepository;

        this.chatMessageRepository = chatMessageRepository;
    }

    /**
     * =========================================================
     * AI 채팅
     * =========================================================
     *
     * POST /api/chat
     *
     * 새로운 대화방이면
     * 새로운 Chat을 생성한다.
     *
     * 기존 대화방이면
     * 기존 Chat을 가져온다.
     *
     * 이후 기존 대화 내용을 Gemini에게 전달하고
     * 새로운 질문과 답변을 DB에 저장한다.
     */
    @Transactional
    public ChatResponse chat(
            ChatRequest request,
            String email
    ) {

        /*
         * =========================================================
         * 1. 현재 로그인한 회원 조회
         * =========================================================
         */

        Member member = memberRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException(
                                "회원을 찾을 수 없습니다."
                        )
                );


        /*
         * =========================================================
         * 2. 사용자 질문 가져오기
         * =========================================================
         */

        String message = request.getMessage();


        /*
         * =========================================================
         * 3. 대화방 확인
         * =========================================================
         *
         * chatId가 없으면
         * 새로운 대화방을 만든다.
         *
         * chatId가 있으면
         * 현재 회원의 대화방인지 확인한 후 가져온다.
         */

        Chat chat;

        if (request.getChatId() == null) {

            /*
             * 새로운 대화방 생성
             */
            chat = new Chat();

            /*
             * 첫 번째 질문을
             * 대화방 제목으로 사용한다.
             */
            chat.setTitle(message);

            /*
             * 현재 로그인한 회원 연결
             */
            chat.setMember(member);

            /*
             * DB 저장
             */
            chat = chatRepository.save(chat);

        } else {

            /*
             * 기존 대화방 조회
             *
             * chatId만 확인하지 않고
             * member까지 같이 확인한다.
             *
             * 따라서 다른 회원의 대화방을
             * 조회할 수 없다.
             */
            chat = chatRepository
                    .findByIdAndMember(
                            request.getChatId(),
                            member
                    )
                    .orElseThrow(() ->
                            new RuntimeException(
                                    "대화방을 찾을 수 없습니다."
                            )
                    );
        }


        /*
         * =========================================================
         * 4. 기존 대화 내용 조회
         * =========================================================
         */

        List<ChatMessage> history =
                chatMessageRepository
                        .findByChatOrderByCreatedAtAsc(chat);


        /*
         * =========================================================
         * 5. Gemini에게 전달할 프롬프트 생성
         * =========================================================
         */

        StringBuilder prompt = new StringBuilder();


        /*
         * 기존 대화가 있으면
         * 이전 대화 내용을 모두 추가한다.
         */
        if (!history.isEmpty()) {

            prompt.append(
                    "다음은 이전 대화 내용입니다.\n\n"
            );

            /*
             * 이전 메시지를 순서대로 추가
             */
            for (ChatMessage chatMessage : history) {

                /*
                 * USER 또는 ASSISTANT 표시
                 */
                prompt.append(
                        chatMessage
                                .getRole()
                                .name()
                );

                prompt.append(": ");

                /*
                 * 실제 메시지 내용
                 */
                prompt.append(
                        chatMessage.getContent()
                );

                prompt.append("\n");
            }

            prompt.append("\n");
        }


        /*
         * =========================================================
         * 6. 현재 사용자 질문 추가
         * =========================================================
         */

        prompt.append("USER: ");

        prompt.append(message);


        /*
         * =========================================================
         * 7. Gemini 호출
         * =========================================================
         */

        String answer = chatClient
                .prompt()
                .user(prompt.toString())
                .call()
                .content();


        /*
         * =========================================================
         * 8. 사용자 메시지 저장
         * =========================================================
         */

        ChatMessage userMessage =
                new ChatMessage();

        /*
         * 대화방 연결
         */
        userMessage.setChat(chat);

        /*
         * USER 역할 지정
         */
        userMessage.setRole(
                ChatMessage.MessageRole.USER
        );

        /*
         * 사용자 질문 저장
         */
        userMessage.setContent(message);

        /*
         * DB 저장
         */
        chatMessageRepository.save(userMessage);


        /*
         * =========================================================
         * 9. AI 답변 저장
         * =========================================================
         */

        ChatMessage aiMessage =
                new ChatMessage();

        /*
         * 대화방 연결
         */
        aiMessage.setChat(chat);

        /*
         * ASSISTANT 역할 지정
         */
        aiMessage.setRole(
                ChatMessage.MessageRole.ASSISTANT
        );

        /*
         * Gemini 답변 저장
         */
        aiMessage.setContent(answer);

        /*
         * DB 저장
         */
        chatMessageRepository.save(aiMessage);


        /*
         * =========================================================
         * 10. 대화방 수정 시간 갱신
         * =========================================================
         *
         * 마지막으로 대화한 시간이
         * 목록에서 최신으로 표시되도록 한다.
         */
        chat.setUpdatedAt(
                LocalDateTime.now()
        );


        /*
         * =========================================================
         * 11. React에게 응답
         * =========================================================
         *
         * chatId와 AI 답변을 같이 전달한다.
         */
        return new ChatResponse(
                chat.getId(),
                answer
        );
    }


    /**
     * =========================================================
     * 내 대화방 목록 조회
     * =========================================================
     *
     * GET /api/chat
     */
    @Transactional(readOnly = true)
    public List<Chat> getMyChats(
            String email
    ) {

        /*
         * 현재 회원 조회
         */
        Member member = memberRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException(
                                "회원을 찾을 수 없습니다."
                        )
                );


        /*
         * 현재 회원의 대화방만 조회
         *
         * 최신 수정 순서
         */
        return chatRepository
                .findByMemberOrderByUpdatedAtDesc(member);
    }


    /**
     * =========================================================
     * 특정 대화방 메시지 조회
     * =========================================================
     *
     * GET /api/chat/{chatId}/messages
     *
     * 중요:
     *
     * ChatMessage Entity를 그대로 반환하면 안 된다.
     *
     * ChatMessage
     *     ↓
     * Chat
     *     ↓
     * messages
     *     ↓
     * ChatMessage
     *
     * 이런 양방향 참조 때문에
     * Jackson JSON 변환 과정에서
     * nesting depth 오류가 발생할 수 있다.
     *
     * 따라서 ChatMessageResponse DTO로 변환해서 반환한다.
     */
    @Transactional(readOnly = true)
    public List<ChatMessageResponse> getMessages(
            Long chatId,
            String email
    ) {

        /*
         * =========================================================
         * 1. 현재 회원 조회
         * =========================================================
         */

        Member member = memberRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException(
                                "회원을 찾을 수 없습니다."
                        )
                );


        /*
         * =========================================================
         * 2. 현재 회원의 대화방인지 확인
         * =========================================================
         */

        Chat chat = chatRepository
                .findByIdAndMember(
                        chatId,
                        member
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "대화방을 찾을 수 없습니다."
                        )
                );


        /*
         * =========================================================
         * 3. 대화 메시지 조회
         * =========================================================
         *
         * 생성 시간 순서대로 가져온다.
         */

        List<ChatMessage> messages =
                chatMessageRepository
                        .findByChatOrderByCreatedAtAsc(chat);


        /*
         * =========================================================
         * 4. Entity → DTO 변환
         * =========================================================
         *
         * Entity 전체를 반환하지 않고
         *
         * id
         * role
         * content
         *
         * 필요한 값만 반환한다.
         */

        return messages.stream()
                .map(message ->
                        new ChatMessageResponse(
                                message.getId(),
                                message.getRole().name(),
                                message.getContent()
                        )
                )
                .toList();
    }

    /**
     * =============================================================
     * 대화방 삭제
     * =============================================================
     *
     * DELETE /api/chat/{chatId}
     *
     * 현재 로그인한 사용자의 대화방만 삭제할 수 있다.
     *
     * Chat Entity에서
     *
     * @OneToMany(
     *     cascade = CascadeType.ALL,
     *     orphanRemoval = true
     * )
     *
     * 로 설정되어 있기 때문에
     *
     * Chat을 삭제하면
     * 해당 Chat에 속한 ChatMessage도 같이 삭제된다.
     */
    @Transactional
    public void deleteChat(
            Long chatId,
            String email
    ) {

        /*
         * 현재 로그인한 회원 조회
         */
        Member member = memberRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException(
                                "회원을 찾을 수 없습니다."
                        )
                );

        /*
         * 현재 회원의 대화방인지 확인
         *
         * 다른 회원의 대화방 ID를 넣어도
         * 삭제할 수 없도록 한다.
         */
        Chat chat = chatRepository
                .findByIdAndMember(
                        chatId,
                        member
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "대화방을 찾을 수 없습니다."
                        )
                );

        /*
         * 대화방 삭제
         *
         * ChatMessage는 cascade + orphanRemoval에 의해
         * 함께 삭제된다.
         */
        chatRepository.delete(chat);
    }
}