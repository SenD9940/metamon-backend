package com.orinan.api.domain.workspacemember.error;

import com.orinan.api.common.code.CodeIfs;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@AllArgsConstructor
@Getter
public enum WorkspaceMemberErrorCode implements CodeIfs {

    MEMBER_IS_NOT_MASTER(HttpStatus.NOT_FOUND.value(), 5405, "워크스페이스 소유자 권한이 없습니다"),

    MEMBER_NOT_FOUND(HttpStatus.NOT_FOUND.value(), 5404, "워크스페이스에서 유저를 찾을 수 없습니다"),

    ;

    private final Integer httpStatusCode;

    private final Integer code;

    private final String description;
}
