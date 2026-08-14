package org.example.jwtauth.security.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * 현재 로그인한 사용자 정보를 가져오는 유틸 클래스
 */
public final class SecurityUtil {

    /**
     * 생성 금지
     */
    private SecurityUtil() {
    }

    /**
     * 현재 로그인한 사용자 이메일 반환
     */
    public static String getCurrentUserEmail() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {

            throw new IllegalStateException(
                    "로그인 정보가 존재하지 않습니다."
            );

        }

        return authentication.getName();

    }

    /**
     * 현재 로그인한 사용자 권한 반환
     */
    public static String getCurrentUserRole() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {

            throw new IllegalStateException(
                    "로그인 정보가 존재하지 않습니다."
            );

        }

        return authentication.getAuthorities()
                .iterator()
                .next()
                .getAuthority();

    }

}