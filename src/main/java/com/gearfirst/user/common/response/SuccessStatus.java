package com.gearfirst.user.common.response;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public enum SuccessStatus {
    /** 200 SUCCESS */
    SEND_HEALTH_SUCCESS(HttpStatus.OK,"서버 상태 OK"),

    INVITE_CREATED(HttpStatus.CREATED, "회원 초대가 생성되었습니다"),
    LOGOUT_SUCCESS(HttpStatus.OK, "로그아웃 되었습니다"),
    LOGIN_SUCCESS(HttpStatus.OK, "로그인 되었습니다"),
    SEND_TOKEN_REISSUE_SUCCESS(HttpStatus.OK, "토큰 재발급 성공"),
    ACCEPT_SUCCESS(HttpStatus.CREATED,"초대 수락 및 회원 가입이 완료되었습니다." );

    private final HttpStatus httpStatus;
    private final String message;

    public int getStatusCode() {
        return this.httpStatus.value();
    }
}
