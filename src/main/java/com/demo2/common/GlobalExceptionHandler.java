package com.demo2.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.DateTimeException;

/**
 * REST API에서 발생한 예외를 한곳에서 처리해서 ApiResponse 모양으로 돌려줘요.
 */
@Slf4j
@RestControllerAdvice(annotations = RestController.class)
public class GlobalExceptionHandler {

    /** 서비스에서 일부러 던진 예외 (중복 이메일, 권한 없음 등) */
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ApiResponse<Void>> handleApiException(ApiException e) {
        return ResponseEntity.status(e.getStatus()).body(ApiResponse.fail(e.getMessage()));
    }

    /** @Valid 검사에 실패한 경우 → 첫 번째 오류 메시지를 보여줘요 */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException e) {
        FieldError error = e.getBindingResult().getFieldError();
        String message = "입력값을 확인해 주세요.";
        if (error != null) {
            // 숫자 자리에 글자가 오는 등 값 변환 자체가 실패한 경우는 쉬운 문장으로 바꿔요
            message = error.isBindingFailure() ? "요청 형식이 올바르지 않습니다." : error.getDefaultMessage();
        }
        return ResponseEntity.badRequest().body(ApiResponse.fail(message));
    }

    /** JSON 형식 오류, 숫자 자리에 글자 입력, 13월 같은 없는 날짜 등 요청 자체가 잘못된 경우 */
    @ExceptionHandler({HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class,
            MissingServletRequestParameterException.class,
            DateTimeException.class})
    public ResponseEntity<ApiResponse<Void>> handleBadRequest(Exception e) {
        return ResponseEntity.badRequest().body(ApiResponse.fail("요청 형식이 올바르지 않습니다."));
    }

    /** 그 밖의 예상하지 못한 오류 */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleException(Exception e) {
        log.error("서버 오류", e);
        return ResponseEntity.internalServerError().body(ApiResponse.fail("서버 오류가 발생했습니다."));
    }
}