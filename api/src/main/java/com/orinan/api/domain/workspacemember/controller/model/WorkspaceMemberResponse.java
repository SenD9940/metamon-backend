package com.orinan.api.domain.workspacemember.controller.model;

import com.orinan.db.workspacemember.enums.WorkspaceMemberRole;
import com.orinan.db.workspacemember.enums.WorkspaceMemberStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkspaceMemberResponse {

    private Long id;

    private Long workspaceId;

    private Long userId;

    private String email;

    private String name;

    private LocalDateTime joinedAt;

    private WorkspaceMemberStatus status;

    private WorkspaceMemberRole role;
}
