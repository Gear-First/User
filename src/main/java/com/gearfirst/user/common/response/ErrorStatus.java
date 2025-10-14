package com.gearfirst.user.common.response;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public enum ErrorStatus {
    /** 400 BAD_REQUEST */
    VALIDATION_REQUEST_MISSING_EXCEPTION(HttpStatus.BAD_REQUEST, "요청 값이 입력되지 않았습니다."),
    INVALID_INVITE_TOKEN(HttpStatus.BAD_REQUEST, "유효하지 않은 초대 토큰입니다."),
    INVITE_PASSWORD_POLICY(HttpStatus.BAD_REQUEST, "비밀번호 정책을 위반하였습니다. 8자 이상, 대/소/숫/특수문자 각 1개 이상 포함해야 합니다."),
    INVALID_PASSWORD(HttpStatus.BAD_REQUEST, "비밀번호가 올바르지 않습니다."),
    INVALID_EMAIL(HttpStatus.BAD_REQUEST, "이메일 형식이 올바르지 않습니다."),
    INVALID_TOKEN(HttpStatus.BAD_REQUEST, "유효하지 않은 토큰입니다."),

    /** 401 UNAUTHORIZED */
    USER_UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "인증되지 않은 사용자입니다."),
    AUTH_BAD_CREDENTIALS(HttpStatus.UNAUTHORIZED, "자격 증명이 올바르지 않습니다."),
    TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED, "액세스 토큰이 만료되었습니다."),
    TOKEN_INVALID(HttpStatus.UNAUTHORIZED, "액세스 토큰이 유효하지 않거나 손상되었습니다."),
    USER_BLACKLISTED(HttpStatus.UNAUTHORIZED, "차단된 사용자입니다. 관리자에게 문의하세요."),

    /** 404 NOT_FOUND */
    NOT_FOUND_MEMBER_EXCEPTION(HttpStatus.NOT_FOUND, "존재하지 않는 사용자 입니다."),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND, "존재하지 않는 사용자입니다."),

    /** 409 CONFLICT */
    INVITE_ALREADY_USED(HttpStatus.CONFLICT, "이미 사용된 초대입니다."),
    INVITE_EXPIRED(HttpStatus.CONFLICT, "만료된 초대입니다."),
    INVITE_EMAIL_DUPLICATE(HttpStatus.CONFLICT, "이미 초대되었거나 가입된 이메일입니다."),

    /** 500 SERVER_ERROR */
    FAIL_UPLOAD_EXCEPTION(HttpStatus.INTERNAL_SERVER_ERROR,"파일 업로드 실패하였습니다."), ;

    private final HttpStatus httpStatus;
    private final String message;

    public int getStatusCode() {
        return this.httpStatus.value();
    }
}
