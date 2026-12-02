package com.orinan.api.domain.workspaceinvitation.controller.model;

import com.orinan.db.workspaceinvitaion.enums.WorkspaceInvitationRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorkspaceInvitationInviteRequest {

    @NotNull
    private Long workspaceId;

    @NotNull
    private Long userId;

    @NotNull
    private WorkspaceInvitationRole role;
}
