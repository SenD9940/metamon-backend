package com.orinan.api.domain.workspacemember.controller.model;

import com.orinan.db.workspacemember.enums.WorkspaceMemberRole;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorkspaceMemberJoinRequest {

    @NotNull
    private Long workspaceId;

    @NotNull
    private Long userId;

    @NotBlank
    private WorkspaceMemberRole role;
}
