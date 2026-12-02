package com.orinan.api.domain.workspace.controller;

import com.orinan.api.common.annotation.UserSession;
import com.orinan.api.common.api.Api;
import com.orinan.api.domain.workspace.business.WorkspaceBusiness;
import com.orinan.api.domain.workspace.controller.model.WorkspaceRegisterRequest;
import com.orinan.api.domain.workspace.controller.model.WorkspaceResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


@Slf4j
@RestController
@RequestMapping("/api/workspaces")
@RequiredArgsConstructor
public class WorkspaceApiController {

    private final WorkspaceBusiness workspaceBusiness;

    public Api<WorkspaceResponse> register(
            @RequestBody @Valid WorkspaceRegisterRequest request
    ){
        var response = workspaceBusiness.register(request);
        return Api.OK(response);
    }

}
