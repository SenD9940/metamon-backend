package com.orinan.api.domain.workspaceinvitation.controller;

import com.orinan.api.common.api.Api;
import com.orinan.api.domain.workspaceinvitation.business.WorkspaceInvitationBusiness;
import com.orinan.api.domain.workspaceinvitation.controller.model.WorkspaceInvitationInviteRequest;
import com.orinan.api.domain.workspaceinvitation.controller.model.WorkspaceInvitationResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/workspace-invitations")
@RequiredArgsConstructor
public class WorkspaceInvitationApiController {

    private final WorkspaceInvitationBusiness workspaceInvitationBusiness;

    @PostMapping("/invite")
    public Api<WorkspaceInvitationResponse> invite(
            @RequestBody @Valid WorkspaceInvitationInviteRequest request
    ){
        var response = workspaceInvitationBusiness.invite(request);
        return Api.OK(response);
    }
}
