package org.example.jwtauth.exception;

/**
 * 회원을 찾지 못한 경우 발생
 */
public class MemberNotFoundException extends RuntimeException {

    public MemberNotFoundException(String message) {
        super(message);
    }

}