package com.orinan.api.domain.workspaceinvitation.controller;

import com.orinan.api.common.api.Api;
import com.orinan.api.domain.workspaceinvitation.business.WorkspaceInvitationBusiness;
import com.orinan.api.domain.workspaceinvitation.controller.model.WorkspaceInvitationAcceptRequest;
import com.orinan.api.domain.workspaceinvitation.controller.model.WorkspaceInvitationResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/open-api/workspace-invitations")
@RequiredArgsConstructor
public class WorkspaceInvitationOpenApiController {

    private final WorkspaceInvitationBusiness workspaceInvitationBusiness;

    @PostMapping("/accept")
    public Api<WorkspaceInvitationResponse> accept(
            @RequestBody @Valid WorkspaceInvitationAcceptRequest request
    ){
        var response = workspaceInvitationBusiness.accept(request);
        return Api.OK(response);
    }
}
