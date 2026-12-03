package com.orinan.db.workspacemember.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum WorkspaceMemberStatus {

    JOINED("참여됨"),
    KICKED("차단됨"),
    LEFT("탈퇴됨")

    ;

    private final String description;
}
