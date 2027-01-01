package com.contilo.global.error;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 의도적으로 던진 비즈니스 예외
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusiness(BusinessException e) {
        ErrorCode errorCode = e.getErrorCode();
        log.warn("BusinessException: {}", errorCode.getCode());

        return ResponseEntity
                .status(errorCode.getStatus())
                .body(ErrorResponse.of(errorCode));
    }

    // @Valid 검증 실패 → 필드별 사유를 errors에 담음
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e) {
        List<ErrorResponse.FieldError> errors = e.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> new ErrorResponse.FieldError(
                        error.getField(),
                        error.getDefaultMessage()))
                .toList();

        return ResponseEntity
                .status(GlobalErrorCode.INVALID_INPUT.getStatus())
                .body(ErrorResponse.of(GlobalErrorCode.INVALID_INPUT, errors));
    }

    // 없는 주소. 정적 리소스 핸들러가 먼저 잡아 NoResourceFoundException으로 옴
    @ExceptionHandler({NoResourceFoundException.class, NoHandlerFoundException.class})
    public ResponseEntity<ErrorResponse> handleNotFound(Exception e) {
        log.warn("No handler: {}", e.getMessage());

        return ResponseEntity
                .status(GlobalErrorCode.NOT_FOUND.getStatus())
                .body(ErrorResponse.of(GlobalErrorCode.NOT_FOUND));
    }

    // POST 자리에 GET을 보내는 등 지원하지 않는 요청 방식
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethodNotAllowed(HttpRequestMethodNotSupportedException e) {
        log.warn("Method not allowed: {}", e.getMethod());

        return ResponseEntity
                .status(GlobalErrorCode.METHOD_NOT_ALLOWED.getStatus())
                .body(ErrorResponse.of(GlobalErrorCode.METHOD_NOT_ALLOWED));
    }

    // 본문 JSON이 깨졌거나, 숫자 자리에 글자가 와서 파싱에 실패함
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleNotReadable(HttpMessageNotReadableException e) {
        log.warn("Unreadable body: {}", e.getMessage());

        return ResponseEntity
                .status(GlobalErrorCode.INVALID_INPUT.getStatus())
                .body(ErrorResponse.of(GlobalErrorCode.INVALID_INPUT));
    }

    // /projects/abc 처럼 경로 변수나 쿼리 파라미터의 타입이 맞지 않음
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        log.warn("Type mismatch: {}", e.getName());

        // 어느 값이 문제인지 프론트가 알 수 있게 필드명을 담음
        List<ErrorResponse.FieldError> errors = List.of(
                new ErrorResponse.FieldError(e.getName(), "형식이 올바르지 않아요."));

        return ResponseEntity
                .status(GlobalErrorCode.INVALID_INPUT.getStatus())
                .body(ErrorResponse.of(GlobalErrorCode.INVALID_INPUT, errors));
    }

    // 필수 쿼리 파라미터가 아예 빠짐
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ErrorResponse> handleMissingParam(MissingServletRequestParameterException e) {
        log.warn("Missing parameter: {}", e.getParameterName());

        List<ErrorResponse.FieldError> errors = List.of(
                new ErrorResponse.FieldError(e.getParameterName(), "필수 항목이에요."));

        return ResponseEntity
                .status(GlobalErrorCode.INVALID_INPUT.getStatus())
                .body(ErrorResponse.of(GlobalErrorCode.INVALID_INPUT, errors));
    }

    // 아래 Exception 핸들러가 삼키지 않도록 다시 던짐.
    // Spring Security의 ExceptionTranslationFilter가 받아 CustomAccessDeniedHandler로 넘김
    @ExceptionHandler(AccessDeniedException.class)
    public void handleAccessDenied(AccessDeniedException e) throws AccessDeniedException {
        throw e;
    }

    // 예상 못 한 예외 → 스택트레이스 남기고 500
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpected(Exception e) {
        log.error("Unexpected exception", e);

        return ResponseEntity
                .status(GlobalErrorCode.INTERNAL_ERROR.getStatus())
                .body(ErrorResponse.of(GlobalErrorCode.INTERNAL_ERROR));
    }
}