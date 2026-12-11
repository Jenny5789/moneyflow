package com.demo2.common;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * 서비스에서 "이런 이유로 처리할 수 없어요"를 알릴 때 던지는 예외.
 * GlobalExceptionHandler가 받아서 HTTP 상태 코드 + 메시지로 바꿔 줘요.
 */
@Getter
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }
}