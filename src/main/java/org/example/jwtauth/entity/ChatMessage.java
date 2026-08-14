package org.example.jwtauth.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * AI 대화 메시지 Entity
 *
 * 실제 대화 내용을 저장한다.
 */
@Entity
@Table(name = "chat_message")
@Getter
@Setter
public class ChatMessage {

    /**
     * 메시지 ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 어떤 대화방에 속해 있는지
     *
     * ChatMessage → Chat 방향은
     * JSON으로 반환할 필요가 없다.
     *
     * 그렇지 않으면
     *
     * Chat
     *  → messages
     *      → chat
     *          → messages
     *              → chat
     *
     * 형태로 무한 순환하게 된다.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chat_id", nullable = false)

    // JSON 변환 시 부모 Chat을 다시 따라가지 않도록 한다.
    @JsonIgnore
    private Chat chat;

    /**
     * 메시지 역할
     *
     * USER
     * ASSISTANT
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MessageRole role;

    /**
     * 실제 메시지 내용
     */
    @Column(nullable = false, columnDefinition = "LONGTEXT")
    private String content;

    /**
     * 메시지 생성 시간
     */
    @Column(nullable = false)
    private LocalDateTime createdAt;

    /**
     * 생성 시간 자동 저장
     */
    @PrePersist
    protected void onCreate() {

        createdAt = LocalDateTime.now();
    }

    /**
     * 메시지 역할
     */
    public enum MessageRole {

        USER,

        ASSISTANT
    }
}