package com.orinan.api.domain.workspaceinvitation.controller.model;

import com.orinan.db.user.UserEntity;
import com.orinan.db.worksapce.WorkspaceEntity;
import com.orinan.db.workspaceinvitaion.enums.WorkspaceInvitationRole;
import com.orinan.db.workspaceinvitaion.enums.WorkspaceInvitationStatus;
import jakarta.persistence.*;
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

    private String uuid;

    private WorkspaceInvitationStatus status;

    private WorkspaceInvitationRole role;

    private LocalDateTime acceptedAt;

    private LocalDateTime expiresAt;

    private LocalDateTime createdAt;
}
