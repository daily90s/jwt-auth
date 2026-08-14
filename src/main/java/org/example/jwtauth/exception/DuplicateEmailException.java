package org.example.jwtauth.exception;

/**
 * 이미 가입된 이메일일 경우 발생
 */
public class DuplicateEmailException extends RuntimeException {

    public DuplicateEmailException(String message) {
        super(message);
    }

}