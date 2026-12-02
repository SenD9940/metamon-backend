package com.orinan.db.worksapce.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum WorkspaceStatus {

    REGISTERED("등록됨"),
    UNREGISTERED("삭제됨")

    ;

    private final String description;
}
