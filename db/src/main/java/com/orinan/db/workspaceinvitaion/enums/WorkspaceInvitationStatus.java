package com.orinan.db.workspaceinvitaion.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum WorkspaceInvitationStatus {

    PENDING("대기중"),
    JOINED("참여됨"),
    REJECTED("거절됨")

    ;

    private final String description;
}
