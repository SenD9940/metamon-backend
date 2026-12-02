package com.orinan.db.workspacemember.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum WorkspaceMemberRole {


    MASTER("마스터"),
    MANAGER("매니저"),
    MEMBER("맴버")

    ;

    private final String description;
}
