package com.orinan.api.common.code;

import com.orinan.api.common.code.CodeIfs;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@AllArgsConstructor
@Getter
public enum ApiCode implements CodeIfs {

    OK(200, 200, "성공"),

    FORBIDDEN(403, 403, "요청을 수행할 권한이 없습니다."),
    CONFLICT(409, 409, "현재 상태와 충돌하는 요청입니다."),

    BAD_REQUEST(HttpStatus.BAD_REQUEST.value(), 400, "잘못된 요청입니다"),

    // 도메인 오류와 같은 응답 구조로 잘못된 경로와 HTTP 메서드를 표현합니다.
    NOT_FOUND(HttpStatus.NOT_FOUND.value(), 404, "요청한 경로를 찾을 수 없습니다."),

    METHOD_NOT_ALLOWED(HttpStatus.METHOD_NOT_ALLOWED.value(), 405, "허용되지 않은 HTTP 메서드입니다."),

    SERVER_ERROR(HttpStatus.INTERNAL_SERVER_ERROR.value(), 500, "서버 에러가 발생하였습니다"),

    NULL_POINT(HttpStatus.INTERNAL_SERVER_ERROR.value(), 512, "데이터가 존재하지 않습니다")

    ;

    private final Integer httpStatusCode;

    private final Integer code;

    private final String description;
}
