package org.example.jwtauth.post.controller;

import org.example.jwtauth.post.dto.PostRequest;
import org.example.jwtauth.post.dto.PostResponse;
import org.example.jwtauth.post.service.PostService;
import org.example.jwtauth.security.util.SecurityUtil;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 게시글 관련 API
 *
 * 담당 기능
 * 1. 게시글 작성
 * 2. 게시글 목록 조회
 * 3. 게시글 상세 조회
 * 4. 게시글 수정
 * 5. 게시글 삭제
 */
@RestController
@RequestMapping("/api/posts")
public class PostController {

    /**
     * 게시글 서비스
     */
    private final PostService postService;

    /**
     * 생성자 주입
     */
    public PostController(PostService postService) {
        this.postService = postService;
    }

    /**
     * 게시글 작성
     */
    @PostMapping
    public ResponseEntity<Void> create(
            @RequestBody PostRequest request
    ) {

        postService.create(
                request,
                SecurityUtil.getCurrentUserEmail()
        );

        return ResponseEntity.ok().build();

    }

    /**
     * 게시글 목록 조회
     */
    @GetMapping
    public Page<PostResponse> getPosts(

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "10")
            int size,

            @RequestParam(required = false)
            String keyword

    ) {

        return postService.getPosts(
                page,
                size,
                keyword
        );

    }

    /**
     * 게시글 상세 조회
     */
    @GetMapping("/{id}")
    public PostResponse getPost(
            @PathVariable Long id
    ) {

        return postService.getPost(id);

    }

    /**
     * 게시글 수정
     */
    @PutMapping("/{id}")
    public ResponseEntity<Void> update(

            @PathVariable Long id,

            @RequestBody PostRequest request

    ) {

        postService.update(

                id,

                request,

                SecurityUtil.getCurrentUserEmail()

        );

        return ResponseEntity.ok().build();

    }

    /**
     * 게시글 삭제
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id
    ) {

        postService.delete(

                id,

                SecurityUtil.getCurrentUserEmail()

        );

        return ResponseEntity.ok().build();

    }

}