package com.orinan.api.domain.workspaceinvitation.controller.model;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class WorkspaceInvitationAcceptRequest {

    @NotBlank
    private String uuid;
}
