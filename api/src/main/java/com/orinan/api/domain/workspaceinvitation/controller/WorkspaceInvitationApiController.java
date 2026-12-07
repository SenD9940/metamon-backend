package com.orinan.api.domain.workspaceinvitation.controller;

import com.orinan.api.common.api.Api;
import com.orinan.api.domain.workspaceinvitation.business.WorkspaceInvitationBusiness;
import com.orinan.api.domain.workspaceinvitation.controller.model.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workspace-invitations")
@RequiredArgsConstructor
public class WorkspaceInvitationApiController {

    private final WorkspaceInvitationBusiness workspaceInvitationBusiness;

    @PostMapping("/invite")
    public Api<WorkspaceInvitationResponse> invite(@AuthenticationPrincipal String email,
                                                   @RequestBody @Valid WorkspaceInvitationInviteRequest request) {
        return Api.OK(workspaceInvitationBusiness.invite(email, request));
    }

    @PostMapping
    public Api<WorkspaceInvitationResponse> inviteByEmail(@AuthenticationPrincipal String email,
                                                          @RequestBody @Valid WorkspaceInvitationEmailRequest request) {
        return Api.OK(workspaceInvitationBusiness.inviteByEmail(email, request));
    }

    @GetMapping
    public Api<List<WorkspaceInvitationResponse>> list(@AuthenticationPrincipal String email, @RequestParam Long workspaceId) {
        return Api.OK(workspaceInvitationBusiness.list(email, workspaceId));
    }

    @GetMapping("/received")
    public Api<List<WorkspaceInvitationResponse>> received(@AuthenticationPrincipal String email) {
        return Api.OK(workspaceInvitationBusiness.received(email));
    }

    @PutMapping("/{id}/accept")
    public Api<WorkspaceInvitationResponse> accept(@AuthenticationPrincipal String email, @PathVariable Long id) {
        return Api.OK(workspaceInvitationBusiness.accept(email, id));
    }

    @DeleteMapping("/{id}")
    public Api<WorkspaceInvitationResponse> cancel(@AuthenticationPrincipal String email, @PathVariable Long id) {
        return Api.OK(workspaceInvitationBusiness.cancel(email, id));
    }
}
