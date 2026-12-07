package com.orinan.api.domain.workspace.controller.model;

import com.orinan.db.worksapce.enums.WorkspaceStatus;
import com.orinan.db.workspacemember.enums.WorkspaceMemberRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkspaceResponse {

    private Long id;

    private String name;

    private WorkspaceStatus status;

    private LocalDateTime registeredAt;

    private LocalDateTime unRegisteredAt;

    private LocalDateTime updateAt;

    private Long ownerId;

    private WorkspaceMemberRole role;

    private PassStatus passStatus;

    private LocalDateTime passExpiresAt;

    public enum PassStatus { PENDING, ACTIVE, EXPIRED }
}
