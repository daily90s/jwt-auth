package org.example.jwtauth.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 게시글(Entity)
 */
@Entity
@Table(name = "post")
public class Post {

    /**
     * 게시글 PK
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 게시글 제목
     */
    @Column(nullable = false)
    private String title;

    /**
     * 게시글 내용
     * TEXT 타입으로 저장
     */
    @Column(columnDefinition = "TEXT", nullable = false)
    private String content;

    /**
     * 작성자(Member)
     * 여러 게시글은 한 명의 회원이 작성할 수 있다.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id")
    private Member member;

    /**
     * 작성일
     */
    @Column(nullable = false)
    private LocalDateTime createdAt;

    /**
     * 수정일
     */
    @Column(nullable = false)
    private LocalDateTime updatedAt;

    /**
     * JPA 기본 생성자
     */
    public Post() {
    }

    /**
     * 게시판 조회수
     */
    @Column(nullable = false)
    private int viewCount = 0;

    /**
     * 최초 저장(INSERT) 전에 자동 실행
     *
     * 작성일과 수정일을 현재 시간으로 설정
     */
    @PrePersist
    public void prePersist() {

        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();

    }

    /**
     * 수정(UPDATE) 전에 자동 실행
     *
     * 수정일만 현재 시간으로 변경
     */
    @PreUpdate
    public void preUpdate() {

        this.updatedAt = LocalDateTime.now();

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

    public Member getMember() {
        return member;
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

    // =========================
    // Setter
    // =========================

    public void setTitle(String title) {
        this.title = title;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setMember(Member member) {
        this.member = member;
    }

    public void increaseViewCount() {

        this.viewCount++;

    }

    /**
     * 게시글 생성
     */
    public Post(
            String title,
            String content,
            Member member
    ) {
        this.title = title;
        this.content = content;
        this.member = member;
    }

    /**
     * 게시글 수정
     */
    public void update(
            String title,
            String content
    ) {
        this.title = title;
        this.content = content;
    }

}