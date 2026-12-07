package com.orinan.api.domain.workspace.error;

import com.orinan.api.common.code.CodeIfs;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@AllArgsConstructor
@Getter
public enum WorkspaceErrorCode implements CodeIfs {


    ACCESS_DENIED(403, 3403, "워크스페이스 접근 권한이 없습니다."),
    PASS_REQUIRED(402, 3402, "활성 이용권이 필요합니다."),
    WORKSPACE_NOT_FOUND(HttpStatus.NOT_FOUND.value(), 3404, "존재하지 않는 워크스페이스 입니다."),

    ;

    private final Integer httpStatusCode;

    private final Integer code;

    private final String description;
}
