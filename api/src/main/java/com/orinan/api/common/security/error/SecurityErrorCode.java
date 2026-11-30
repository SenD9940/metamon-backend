package com.orinan.api.common.security.error;

import com.orinan.api.common.code.CodeIfs;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum SecurityErrorCode implements CodeIfs {

    UNAUTHORIZED(HttpStatus.UNAUTHORIZED.value(), 1401, "이메일 또는 비밀번호가 일치하지 않습니다."),
    // 기존 응답 코드 1401을 유지하면서 토큰 만료의 기본 메시지를 구분합니다.
    TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED.value(), 1401, "토큰이 만료되었습니다."),
    INTERNAL_SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR.value(), 1505, "로그인 처리 중 오류가 발생했습니다"),
    // 로그인과 API 접근에서 공통으로 사용하는 권한 오류입니다.
    FORBIDDEN(HttpStatus.FORBIDDEN.value(), 1403, "접근 권한이 없습니다.")
    ;

    private final Integer httpStatusCode;

    private final Integer code;

    private final String description;
}
