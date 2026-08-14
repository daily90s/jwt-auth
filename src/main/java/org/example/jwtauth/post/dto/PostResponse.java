package org.example.jwtauth.post.dto;

import java.time.LocalDateTime;

/**
 * 게시글 조회 응답 DTO
 *
 * 클라이언트(React)에게 게시글 정보를 전달한다.
 *
 * 응답 데이터
 * - 게시글 번호
 * - 제목
 * - 내용
 * - 작성자
 * - 작성일
 * - 수정일
 */
public class PostResponse {

    /**
     * 게시글 ID
     */
    private Long id;

    /**
     * 게시글 제목
     */
    private String title;

    /**
     * 게시글 내용
     */
    private String content;

    /**
     * 작성자 이름
     */
    private String writer;

    /**
     * 게시글 작성일
     */
    private LocalDateTime createdAt;

    /**
     * 게시글 수정일
     */
    private LocalDateTime updatedAt;

    /**
     * 게시글 조회수
     */
    private int viewCount;

    /**
     * 생성자
     */
    public PostResponse(
            Long id,
            String title,
            String content,
            String writer,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            int viewCount
    ) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.writer = writer;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.viewCount = viewCount;
    }

    // =========================
    // Getter
    // =========================

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public String getWriter() {
        return writer;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public int getViewCount() {
        return viewCount;
    }
}