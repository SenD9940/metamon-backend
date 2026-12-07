package com.orinan.api.domain.workspace.controller;

import com.orinan.api.common.api.Api;
import com.orinan.api.domain.workspace.business.WorkspaceBusiness;
import com.orinan.api.domain.workspace.controller.model.WorkspaceRegisterRequest;
import com.orinan.api.domain.workspace.controller.model.WorkspaceResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/workspaces")
@RequiredArgsConstructor
public class WorkspaceApiController {

    private final WorkspaceBusiness workspaceBusiness;

    @GetMapping
    public Api<List<WorkspaceResponse>> list(@AuthenticationPrincipal String email) {
        return Api.OK(workspaceBusiness.list(email));
    }

    @GetMapping("/{workspaceId}")
    public Api<WorkspaceResponse> detail(@AuthenticationPrincipal String email, @PathVariable Long workspaceId) {
        return Api.OK(workspaceBusiness.detail(email, workspaceId));
    }

    @PostMapping("/register")
    public Api<WorkspaceResponse> register(
            @RequestBody @Valid WorkspaceRegisterRequest request,
            @AuthenticationPrincipal String email
    ){
        var response = workspaceBusiness.register(request, email);
        return Api.OK(response);
    }

}
