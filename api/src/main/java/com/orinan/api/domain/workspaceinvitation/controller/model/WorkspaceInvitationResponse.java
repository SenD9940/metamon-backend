package com.orinan.api.domain.workspaceinvitation.controller.model;

import com.orinan.db.workspaceinvitaion.enums.WorkspaceInvitationStatus;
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
public class WorkspaceInvitationResponse {

    private Long id;

    private Long userId;

    private Long workspaceId;
    private String workspaceName;
    private String email;

    private WorkspaceInvitationStatus status;

    private WorkspaceMemberRole role;

    private String uuid;

    private LocalDateTime acceptedAt;

    private LocalDateTime expiresAt;

    private LocalDateTime createdAt;
}
