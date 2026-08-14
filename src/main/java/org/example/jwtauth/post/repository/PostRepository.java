package org.example.jwtauth.post.repository;

import org.example.jwtauth.entity.Post;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * 게시글 Repository
 *
 * JpaRepository를 상속하면
 * 기본 CRUD 기능을 사용할 수 있다.
 *
 * 제공되는 주요 메서드
 * - save()
 * - findById()
 * - findAll()
 * - delete()
 * - existsById()
 */

/**
 * 게시글 Repository
 */
public interface PostRepository
        extends JpaRepository<Post, Long> {

    /**
     * 제목으로 게시글 검색
     */
    Page<Post> findByTitleContaining(
            String keyword,
            Pageable pageable
    );

}