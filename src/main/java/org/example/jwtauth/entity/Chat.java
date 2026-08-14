package org.example.jwtauth.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * AI 대화방 Entity
 *
 * 하나의 Chat은 하나의 대화방을 의미한다.
 */
@Entity
@Table(name = "chat")
@Getter
@Setter
public class Chat {

    /**
     * 대화방 ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 대화방 제목
     */
    private String title;

    /**
     * 대화방을 만든 회원
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)

    // Chat을 JSON으로 변환할 때 Member까지 따라가지 않도록 한다.
    @JsonIgnore
    private Member member;

    /**
     * 대화 메시지 목록
     *
     * Chat → ChatMessage 방향으로만 사용한다.
     *
     * JSON 응답에서는 제외한다.
     *
     * 메시지를 조회할 때는
     * GET /api/chat/{chatId}/messages
     * API를 따로 사용한다.
     */
    @OneToMany(
            mappedBy = "chat",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("createdAt ASC")

    // 무한 순환 방지
    @JsonIgnore
    private List<ChatMessage> messages = new ArrayList<>();

    /**
     * 생성 시간
     */
    @Column(nullable = false)
    private LocalDateTime createdAt;

    /**
     * 수정 시간
     */
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    /**
     * Entity 생성 시 시간 설정
     */
    @PrePersist
    protected void onCreate() {

        LocalDateTime now = LocalDateTime.now();

        createdAt = now;
        updatedAt = now;
    }

    /**
     * Entity 수정 시 시간 갱신
     */
    @PreUpdate
    protected void onUpdate() {

        updatedAt = LocalDateTime.now();
    }

    /**
     * 메시지 추가
     */
    public void addMessage(ChatMessage message) {

        messages.add(message);

        message.setChat(this);
    }
}