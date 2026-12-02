package com.orinan.api.domain.workspacemember.converter;

import com.orinan.api.common.annotation.Converter;
import com.orinan.api.domain.workspacemember.controller.model.WorkspaceMemberJoinRequest;
import com.orinan.api.domain.workspacemember.controller.model.WorkspaceMemberResponse;
import com.orinan.db.workspacemember.WorkspaceMemberEntity;

@Converter
public class WorkspaceMemberConverter {

    public WorkspaceMemberResponse toResponse(WorkspaceMemberEntity entity) {
        return WorkspaceMemberResponse.builder()
                .id(entity.getId())
                .workspaceId(entity.getWorkspaceEntity().getId())
                .userId(entity.getUserEntity().getId())
                .role(entity.getRole())
                .build();
    }
}
