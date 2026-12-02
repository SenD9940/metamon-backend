package com.orinan.api.domain.workspaceinvitation.error;

import com.orinan.api.common.code.CodeIfs;
import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@AllArgsConstructor
@Getter
public enum WorkspaceInvitationErrorCode implements CodeIfs {


    WORKSPACE_INVITATION_EXPIRED(HttpStatus.GONE.value(), 4410, "초대 링크가 만료 되었습니다"),
    WORKSPACE_INVITATION_ALREADY_ACCEPTED(HttpStatus.CONFLICT.value(), 4409, "이미 수락한 초대 입니다"),
    WORKSPACE_INVITATION_NOT_FOUND(HttpStatus.NOT_FOUND.value(), 4404, "워크스페이스 초대 내역이 존재하지 않습니다"),

    ;

    private final Integer httpStatusCode;

    private final Integer code;

    private final String description;
}
