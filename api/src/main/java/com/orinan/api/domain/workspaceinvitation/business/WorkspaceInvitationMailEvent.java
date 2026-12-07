package com.orinan.api.domain.workspaceinvitation.business;

public record WorkspaceInvitationMailEvent(String workspaceName, String email, String uuid) {
}
