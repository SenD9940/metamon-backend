package com.orinan.api.domain.workspacemember.controller;

import com.orinan.api.common.api.Api;
import com.orinan.api.domain.workspacemember.business.WorkspaceMemberBusiness;
import com.orinan.api.domain.workspacemember.controller.model.WorkspaceMemberJoinRequest;
import com.orinan.api.domain.workspacemember.controller.model.WorkspaceMemberResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workspace-members")
@RequiredArgsConstructor
public class WorkspaceMemberApiController {

    private final WorkspaceMemberBusiness workspaceMemberBusiness;

    @GetMapping("/join")
    public Api<WorkspaceMemberResponse> join(
            @RequestBody @Valid WorkspaceMemberJoinRequest request
    ){
        var response = workspaceMemberBusiness.join(request);
        return Api.OK(response);
    }
}
