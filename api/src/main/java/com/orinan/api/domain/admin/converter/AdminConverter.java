package com.orinan.api.domain.admin.converter;

import com.orinan.api.common.annotation.Converter;
import com.orinan.api.domain.admin.controller.model.AdminModels;
import com.orinan.api.domain.user.converter.UserConverter;
import com.orinan.api.domain.workspace.converter.WorkspaceConverter;
import com.orinan.db.user.UserEntity;
import com.orinan.db.worksapce.WorkspaceEntity;
import com.orinan.db.workspacemember.WorkspaceMemberEntity;
import lombok.RequiredArgsConstructor;

@Converter
@RequiredArgsConstructor
public class AdminConverter {

    private final UserConverter userConverter;
    private final WorkspaceConverter workspaceConverter;

    public AdminModels.Settings toSettings(UserEntity user) {
        return new AdminModels.Settings(!Boolean.FALSE.equals(user.getShowRecentActivity()),
                user.getAdminPageSize() == null ? 8 : user.getAdminPageSize());
    }

    public AdminModels.UserDetail toUserDetail(UserEntity user, long ownedWorkspaces) {
        return new AdminModels.UserDetail(userConverter.toResponse(user), ownedWorkspaces);
    }

    public AdminModels.WorkspaceRow toWorkspaceRow(WorkspaceEntity workspace, WorkspaceMemberEntity owner, long memberCount) {
        var user = owner == null ? null : owner.getUserEntity();
        return new AdminModels.WorkspaceRow(workspaceConverter.toResponse(workspace, user == null ? null : user.getId(), null),
                user == null ? null : user.getName(), memberCount);
    }
}
