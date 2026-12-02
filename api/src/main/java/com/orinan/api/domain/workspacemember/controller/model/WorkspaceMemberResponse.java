package com.orinan.api.domain.workspacemember.controller.model;

import com.orinan.db.workspacemember.enums.WorkspaceMemberRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkspaceMemberResponse {

    private Long id;

    private Long workspaceId;

    private Long userId;

    private WorkspaceMemberRole role;
}
