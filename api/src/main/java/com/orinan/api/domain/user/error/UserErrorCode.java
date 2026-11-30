package com.orinan.api.domain.user.error;

import com.orinan.api.common.code.CodeIfs;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@AllArgsConstructor
@Getter
public enum UserErrorCode implements CodeIfs {

    // 회원 조회 실패를 서버 장애와 구분합니다.
    EMAIL_ALREADY_EXISTS(409, 3409, "이미 가입된 이메일입니다. 기존 계정으로 로그인해 주세요."),
    INVALID_PASSWORD(400, 3400, "비밀번호는 8자 이상, UTF-8 기준 72바이트 이하여야 합니다."),
    USER_NOT_FOUND(HttpStatus.NOT_FOUND.value(), 2404, "존재하지 않는 유저입니다."),

    ;

    private final Integer httpStatusCode;

    private final Integer code;

    private final String description;
}
