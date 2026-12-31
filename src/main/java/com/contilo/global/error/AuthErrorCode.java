package com.contilo.global.error;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum AuthErrorCode implements ErrorCode {

    // 프론트가 재발급을 시도하는 유일한 코드. 사용자에게는 보이지 않음
    AUTH_TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "로그인이 만료되었어요."),

    // 재발급 실패. 14일 경과 또는 비밀번호 변경. 화면 E01로 이동함
    AUTH_REFRESH_INVALID(HttpStatus.UNAUTHORIZED, "로그인한 지 오래되어 로그아웃됐어요. 로그인하면 이어서 이용할 수 있어요."),

    // 화면 O01-C. 어느 쪽이 틀렸는지 구분하지 않음 (가입된 이메일 노출 방지)
    AUTH_INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "이메일 또는 비밀번호가 맞지 않아요."),

    // 화면 O01-A. 5회 연속 실패 시 5분 제한
    AUTH_LOGIN_LOCKED(HttpStatus.TOO_MANY_REQUESTS, "로그인을 5번 실패했어요. 5분 뒤에 다시 시도해 주세요.");

    private final HttpStatus status;
    private final String message;

    @Override
    public String getCode() {
        return name();          // enum 이름이 곧 응답의 code 값
    }
}