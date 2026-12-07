package com.orinan.api.domain.platform.controller;

import com.orinan.api.common.api.Api;
import com.orinan.api.domain.platform.business.MetaConnectionBusiness;
import com.orinan.api.domain.platform.controller.model.MetaConnectionModels;
import com.orinan.api.domain.platform.controller.model.PlatformResponses;
import com.orinan.api.external.meta.client.MetaGraphClient.AdEdge;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workspaces/{workspaceId}/platforms/meta")
@RequiredArgsConstructor
public class MetaConnectionApiController {

    private final MetaConnectionBusiness business;

    @PostMapping("/oauth/start")
    public Api<MetaConnectionModels.Authorization> start(@AuthenticationPrincipal String email, @PathVariable Long workspaceId) {
        return Api.OK(business.start(email, workspaceId));
    }

    @PostMapping("/oauth/exchange")
    public Api<MetaConnectionModels.AccountOptions> exchange(@AuthenticationPrincipal String email, @PathVariable Long workspaceId,
                                                              @Valid @RequestBody MetaConnectionModels.Exchange request) {
        return Api.OK(business.exchange(email, workspaceId, request));
    }

    @PostMapping("/oauth/account")
    public Api<PlatformResponses.Connection> select(@AuthenticationPrincipal String email, @PathVariable Long workspaceId,
                                                      @Valid @RequestBody MetaConnectionModels.SelectAccount request) {
        return Api.OK(business.select(email, workspaceId, request));
    }

    @GetMapping("/marketing/ads")
    public Api<MetaConnectionModels.AdsPage> ads(@AuthenticationPrincipal String email, @PathVariable Long workspaceId,
                                                 @RequestParam AdEdge kind, @RequestParam(required = false) @Size(max = 2048) String after) {
        return Api.OK(business.ads(email, workspaceId, kind, after));
    }

    @GetMapping("/marketing/spend")
    public Api<MetaConnectionModels.Spend> spend(@AuthenticationPrincipal String email, @PathVariable Long workspaceId) {
        return Api.OK(business.spend(email, workspaceId));
    }
}
