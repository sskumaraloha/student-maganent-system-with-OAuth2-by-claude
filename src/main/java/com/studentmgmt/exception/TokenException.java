package com.studentmgmt.exception;

import org.springframework.http.HttpStatus;

public class TokenException extends BusinessException {

    public TokenException(String message) {
        super(message, HttpStatus.UNAUTHORIZED, "TOKEN_ERROR");
    }
}
