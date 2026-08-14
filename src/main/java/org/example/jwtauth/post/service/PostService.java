package org.example.jwtauth.post.service;

import org.example.jwtauth.entity.Member;
import org.example.jwtauth.entity.Post;
import org.example.jwtauth.exception.AccessDeniedException;
import org.example.jwtauth.exception.PostNotFoundException;
import org.example.jwtauth.member.service.MemberService;
import org.example.jwtauth.post.dto.PostRequest;
import org.example.jwtauth.post.dto.PostResponse;
import org.example.jwtauth.post.repository.PostRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 게시글 관련 비즈니스 로직
 *
 * 담당 기능
 * 1. 게시글 작성
 * 2. 게시글 목록 조회
 * 3. 게시글 상세 조회
 * 4. 게시글 수정
 * 5. 게시글 삭제
 */
@Service
public class PostService {

    /**
     * 게시글 Repository
     */
    private final PostRepository postRepository;

    /**
     * 회원 Service
     */
    private final MemberService memberService;

    /**
     * 생성자 주입
     */
    public PostService(
            PostRepository postRepository,
            MemberService memberService
    ) {
        this.postRepository = postRepository;
        this.memberService = memberService;
    }

    /**
     * 게시글 작성
     */
    @Transactional
    public void create(
            PostRequest request,
            String email
    ) {

        // 로그인 회원 조회
        Member member = memberService.findMember(email);

        // 게시글 생성
        Post post = new Post(
                request.getTitle(),
                request.getContent(),
                member
        );

        // 저장
        postRepository.save(post);

    }

    /**
     * 게시글 목록 조회
     */
    @Transactional(readOnly = true)
    public Page<PostResponse> getPosts(
            int page,
            int size,
            String keyword
    ) {

        Pageable pageable = PageRequest.of(page, size);

        // 검색어 없는 경우
        if (keyword == null || keyword.trim().isEmpty()) {

            return postRepository.findAll(pageable)
                    .map(this::toResponse);

        }

        // 제목 검색
        return postRepository.findByTitleContaining(keyword, pageable)
                .map(this::toResponse);

    }

    /**
     * 게시글 상세 조회
     */
    @Transactional
    public PostResponse getPost(Long id) {

        // 게시글 조회
        Post post = findPost(id);

        // 조회수 증가
        post.increaseViewCount();

        return toResponse(post);

    }

    /**
     * 게시글 수정
     */
    @Transactional
    public void update(
            Long id,
            PostRequest request,
            String email
    ) {

        // 게시글 조회
        Post post = findPost(id);

        // 작성자 확인
        validateWriter(post, email);

        // 게시글 수정
        post.update(
                request.getTitle(),
                request.getContent()
        );

    }

    /**
     * 게시글 삭제
     */
    @Transactional
    public void delete(
            Long id,
            String email
    ) {

        // 게시글 조회
        Post post = findPost(id);

        // 작성자 확인
        validateWriter(post, email);

        // 삭제
        postRepository.delete(post);

    }

    /**
     * 게시글 조회
     *
     * 공통 메서드
     */
    private Post findPost(Long id) {

        return postRepository.findById(id)
                .orElseThrow(() ->
                        new PostNotFoundException(
                                "게시글을 찾을 수 없습니다."
                        )
                );

    }

    /**
     * 작성자 검증
     *
     * 본인만 수정/삭제 가능
     */
    private void validateWriter(
            Post post,
            String email
    ) {

        if (!post.getMember().getEmail().equals(email)) {

            throw new AccessDeniedException(
                    "권한이 없습니다."
            );

        }

    }

    /**
     * Entity → DTO 변환
     */
    private PostResponse toResponse(Post post) {

        return new PostResponse(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getMember().getName(),
                post.getCreatedAt(),
                post.getUpdatedAt(),
                post.getViewCount()
        );

    }

}