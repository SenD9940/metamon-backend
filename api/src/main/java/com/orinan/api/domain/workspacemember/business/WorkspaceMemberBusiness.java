package com.orinan.api.domain.workspacemember.business;

import com.orinan.api.common.annotation.Business;
import com.orinan.api.domain.user.service.UserService;
import com.orinan.api.domain.workspace.service.WorkspaceService;
import com.orinan.api.domain.workspacemember.controller.model.WorkspaceMemberJoinRequest;
import com.orinan.api.domain.workspacemember.controller.model.WorkspaceMemberResponse;
import com.orinan.api.domain.workspacemember.converter.WorkspaceMemberConverter;
import com.orinan.api.domain.workspacemember.service.WorkspaceMemberService;
import com.orinan.db.user.enums.UserStatus;
import com.orinan.db.worksapce.enums.WorkspaceStatus;
import com.orinan.db.workspacemember.WorkspaceMemberEntity;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;

@Business
@RequiredArgsConstructor
public class WorkspaceMemberBusiness {

    private final WorkspaceMemberService workspaceMemberService;
    private final WorkspaceService workspaceService;
    private final WorkspaceMemberConverter workspaceMemberConverter;
    private final UserService userService;

    public WorkspaceMemberResponse join(WorkspaceMemberJoinRequest request){
        var savedUserEntity = userService.findByUserIdAndStatusWithThrow(request.getUserId(), UserStatus.REGISTERED);
        var savedWorkspaceEntity = workspaceService.findByIdAndStatusWithThrow(request.getWorkspaceId(), WorkspaceStatus.REGISTERED);
        var newEntity = WorkspaceMemberEntity.builder()
                .userEntity(savedUserEntity)
                .workspaceEntity(savedWorkspaceEntity)
                .joinedAt(LocalDateTime.now())
                .role(request.getRole())
                .build();
        var savedEntity = workspaceMemberService.save(newEntity);
        return workspaceMemberConverter.toResponse(savedEntity);
    }
}
