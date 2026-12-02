package com.orinan.db.workspaceinvitaion.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum WorkspaceInvitationRole {


    MASTER("마스터"),
    MANAGER("매니저"),
    MEMBER("맴버")

    ;

    private final String description;
}
