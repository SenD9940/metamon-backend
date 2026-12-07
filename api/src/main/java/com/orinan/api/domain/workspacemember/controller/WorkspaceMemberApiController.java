package com.orinan.api.domain.workspacemember.controller;

import com.orinan.api.common.api.Api;
import com.orinan.api.domain.workspacemember.business.WorkspaceMemberBusiness;
import com.orinan.api.domain.workspacemember.controller.model.WorkspaceMemberKickRequest;
import com.orinan.api.domain.workspacemember.controller.model.WorkspaceMemberResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/workspace-members")
@RequiredArgsConstructor
public class WorkspaceMemberApiController {

    private final WorkspaceMemberBusiness workspaceMemberBusiness;

    @GetMapping
    public Api<List<WorkspaceMemberResponse>> list(@AuthenticationPrincipal String email, @RequestParam Long workspaceId) {
        return Api.OK(workspaceMemberBusiness.list(email, workspaceId));
    }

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
            @RequestBody @Valid WorkspaceMemberKickRequest request,
            @AuthenticationPrincipal String email
    ){
        var response = workspaceMemberBusiness.leave(email, request);
        return Api.OK(response);
    }
}
