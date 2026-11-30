package com.orinan.api.domain.token.error;

import com.orinan.api.common.code.CodeIfs;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
@AllArgsConstructor
public enum RefreshTokenErrorCode implements CodeIfs {

    INVALID_TOKEN_ERROR(HttpStatus.UNAUTHORIZED.value(), 2401, "유효하지 않은 Refresh Token 입니다"),
    BAD_REQUEST(HttpStatus.BAD_REQUEST.value(), 2400, "Refresh Token이 아닙니다"),
    REFRESH_TOKEN_EXPIRED(HttpStatus.UNAUTHORIZED.value(), 2402, "삭제 되었거나 만료된 토큰 입니다")
    ;

    private final Integer httpStatusCode;

    private final Integer code;

    private final String description;
}
