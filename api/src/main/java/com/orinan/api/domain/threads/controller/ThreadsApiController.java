package com.orinan.api.domain.threads.controller;

import com.orinan.api.common.api.Api;
import com.orinan.api.domain.platform.controller.model.PlatformResponses;
import com.orinan.api.domain.threads.business.ThreadsBusiness;
import com.orinan.api.domain.threads.controller.model.ThreadsModels;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workspaces/{workspaceId}/platforms/threads")
@RequiredArgsConstructor
public class ThreadsApiController {

    private final ThreadsBusiness business;

    @PostMapping("/oauth/start")
    public Api<ThreadsModels.Authorization> start(@AuthenticationPrincipal String email, @PathVariable Long workspaceId) {
        return Api.OK(business.start(email, workspaceId));
    }

    @PostMapping("/oauth/exchange")
    public Api<PlatformResponses.Connection> exchange(@AuthenticationPrincipal String email, @PathVariable Long workspaceId,
                                                       @RequestBody @Valid ThreadsModels.Exchange request) {
        return Api.OK(business.finish(email, workspaceId, request));
    }

    @GetMapping("/posts")
    public Api<ThreadsModels.PostPage> posts(@AuthenticationPrincipal String email, @PathVariable Long workspaceId,
            @RequestParam(required = false) @Size(max = 2048) String after,
            @RequestParam(defaultValue = "25") @Min(1) @Max(50) int size) {
        return Api.OK(business.posts(email, workspaceId, after, size));
    }

    @PostMapping("/posts")
    public Api<ThreadsModels.Published> publish(@AuthenticationPrincipal String email, @PathVariable Long workspaceId,
                                                @RequestBody @Valid ThreadsModels.Content request) {
        return Api.OK(business.publish(email, workspaceId, request.text()));
    }

    @DeleteMapping("/connection")
    public Api<Void> disconnect(@AuthenticationPrincipal String email, @PathVariable Long workspaceId) {
        business.disconnect(email, workspaceId);
        return Api.OK(null);
    }
}
