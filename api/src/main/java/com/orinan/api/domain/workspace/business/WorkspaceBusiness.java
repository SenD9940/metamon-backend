package com.orinan.api.domain.workspace.business;

import com.orinan.api.common.annotation.Business;
import com.orinan.api.domain.activity.business.ActivityBusiness;
import com.orinan.api.domain.workspace.controller.model.WorkspaceRegisterRequest;
import com.orinan.api.domain.workspace.controller.model.WorkspaceResponse;
import com.orinan.api.domain.workspace.converter.WorkspaceConverter;
import com.orinan.api.domain.workspace.service.WorkspaceService;
import com.orinan.api.domain.workspacemember.business.WorkspaceMemberBusiness;
import com.orinan.api.domain.workspacemember.service.WorkspaceMemberService;
import com.orinan.db.activity.ActivityEntity;
import com.orinan.db.worksapce.WorkspaceEntity;
import com.orinan.db.worksapce.enums.WorkspaceStatus;
import com.orinan.db.workspacemember.enums.WorkspaceMemberRole;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

@Business
@RequiredArgsConstructor
public class WorkspaceBusiness {

    private final WorkspaceService workspaceService;
    private final WorkspaceConverter workspaceConverter;
    private final WorkspaceMemberBusiness workspaceMemberBusiness;
    private final WorkspaceMemberService workspaceMemberService;
    private final WorkspaceAccess workspaceAccess;
    private final ActivityBusiness activityBusiness;

    @Transactional
    public WorkspaceResponse register(WorkspaceRegisterRequest request, String email) {
        var user = workspaceAccess.requireUser(email);
        var newEntity = workspaceConverter.toEntity(request);
        var now = LocalDateTime.now();
        newEntity.setStatus(WorkspaceStatus.REGISTERED);
        newEntity.setRegisteredAt(now);
        newEntity.setUpdatedAt(now);
        var savedEntity = workspaceService.save(newEntity);
        workspaceMemberBusiness.join(email, savedEntity.getId(), WorkspaceMemberRole.MASTER);
        activityBusiness.record(savedEntity.getId(), ActivityEntity.Kind.WORKSPACE, "워크스페이스 생성", savedEntity.getName());
        return workspaceConverter.toResponse(savedEntity, user.getId(), WorkspaceMemberRole.MASTER);
    }

    @Transactional(readOnly = true)
    public List<WorkspaceResponse> list(String email) {
        var user = workspaceAccess.requireUser(email);
        return workspaceMemberService.listWorkspaces(user).stream()
                .collect(Collectors.toMap(member -> member.getWorkspaceEntity().getId(),
                        member -> member, (first, second) -> first, LinkedHashMap::new))
                .values().stream()
                .map(member -> toResponse(member.getWorkspaceEntity(), member.getRole()))
                .toList();
    }

    @Transactional(readOnly = true)
    public WorkspaceResponse detail(String email, Long workspaceId) {
        var member = workspaceAccess.requireMember(email, workspaceId);
        return toResponse(member.getWorkspaceEntity(), member.getRole());
    }

    private WorkspaceResponse toResponse(WorkspaceEntity workspace, WorkspaceMemberRole role) {
        var ownerId = workspaceMemberService.findOwner(workspace)
                .map(member -> member.getUserEntity().getId()).orElse(null);
        return workspaceConverter.toResponse(workspace, ownerId, role);
    }
}
