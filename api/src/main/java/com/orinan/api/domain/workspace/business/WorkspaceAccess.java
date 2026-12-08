package com.orinan.api.domain.workspace.business;

import com.orinan.api.common.annotation.Business;
import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.user.service.UserService;
import com.orinan.api.domain.workspace.error.WorkspaceErrorCode;
import com.orinan.api.domain.workspace.service.WorkspaceService;
import com.orinan.api.domain.workspacemember.service.WorkspaceMemberService;
import com.orinan.db.crypto.SearchHashEncoder;
import com.orinan.db.user.UserEntity;
import com.orinan.db.user.enums.UserStatus;
import com.orinan.db.worksapce.WorkspaceEntity;
import com.orinan.db.worksapce.enums.WorkspaceStatus;
import com.orinan.db.workspacemember.WorkspaceMemberEntity;
import com.orinan.db.workspacemember.enums.WorkspaceMemberRole;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

@Business
@RequiredArgsConstructor
public class WorkspaceAccess {

    private final WorkspaceService workspaceService;
    private final WorkspaceMemberService workspaceMemberService;
    private final UserService userService;
    private final SearchHashEncoder searchHashEncoder;

    public UserEntity requireUser(String email) {
        var user = userService.findByEmailSearchHashWithThrow(searchHashEncoder.encode(email));
        if (user.getStatus() != UserStatus.REGISTERED) {
            throw new ApiException(WorkspaceErrorCode.ACCESS_DENIED);
        }
        return user;
    }

    public WorkspaceMemberEntity requireMember(String email, Long workspaceId) {
        var workspace = workspaceService.findByIdAndStatusWithThrow(workspaceId, WorkspaceStatus.REGISTERED);
        return requireMembership(workspace, requireUser(email));
    }

    @Transactional(readOnly = true)
    public Long requireMemberId(String email, Long workspaceId) {
        return requireMember(email, workspaceId).getUserEntity().getId();
    }

    public WorkspaceMemberEntity lockMember(String email, Long workspaceId) {
        return requireMembership(workspaceService.lockRegistered(workspaceId), requireUser(email));
    }

    public WorkspaceMemberEntity lockOwner(String email, Long workspaceId) {
        var member = lockMember(email, workspaceId);
        if (member.getRole() != WorkspaceMemberRole.MASTER) {
            throw new ApiException(WorkspaceErrorCode.ACCESS_DENIED);
        }
        return member;
    }

    private WorkspaceMemberEntity requireMembership(WorkspaceEntity workspace, UserEntity user) {
        return workspaceMemberService.findJoined(workspace, user)
                .orElseThrow(() -> new ApiException(WorkspaceErrorCode.ACCESS_DENIED));
    }
}
