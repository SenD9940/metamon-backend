package com.orinan.api.domain.workspacemember.controller;

import com.orinan.api.common.api.Api;
import com.orinan.api.domain.workspacemember.business.WorkspaceMemberBusiness;
import com.orinan.api.domain.workspacemember.controller.model.WorkspaceMemberJoinRequest;
import com.orinan.api.domain.workspacemember.controller.model.WorkspaceMemberKickRequest;
import com.orinan.api.domain.workspacemember.controller.model.WorkspaceMemberResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/workspace-members")
@RequiredArgsConstructor
public class WorkspaceMemberApiController {

    private final WorkspaceMemberBusiness workspaceMemberBusiness;

    @PutMapping("/kick")
    public Api<WorkspaceMemberResponse> kick(
            @RequestBody @Valid WorkspaceMemberKickRequest request,
            @AuthenticationPrincipal String email
    ){
        var response = workspaceMemberBusiness.kick(email, request);
        return Api.OK(response);
    }

    @PutMapping("/leave")
    public Api<WorkspaceMemberResponse> leave(
            @RequestBody @Valid WorkspaceMemberKickRequest request
    ){
        var response = workspaceMemberBusiness.leave(request);
        return Api.OK(response);
    }
}
