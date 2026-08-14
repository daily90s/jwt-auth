package org.example.jwtauth.exception;

/**
 * 비밀번호가 일치하지 않을 경우 발생
 */
public class InvalidPasswordException extends RuntimeException {

    public InvalidPasswordException(String message) {
        super(message);
    }

}