package com.orinan.api.domain.metaad.controller;

import com.orinan.api.common.api.Api;
import com.orinan.api.domain.metaad.business.MetaAdEditBusiness;
import com.orinan.api.domain.metaad.controller.model.MetaAdEditModels;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workspaces/{workspaceId}/platforms/meta/marketing/ads/{adId}")
@RequiredArgsConstructor
public class MetaAdEditApiController {

    private final MetaAdEditBusiness business;

    @GetMapping
    public Api<MetaAdEditModels.Ad> get(@AuthenticationPrincipal String email, @PathVariable Long workspaceId, @PathVariable String adId) {
        return Api.OK(business.get(email, workspaceId, adId));
    }

    @PutMapping
    public Api<MetaAdEditModels.Ad> edit(@AuthenticationPrincipal String email, @PathVariable Long workspaceId, @PathVariable String adId,
                                        @Valid @RequestBody MetaAdEditModels.Edit request) {
        return Api.OK(business.edit(email, workspaceId, adId, request));
    }
}
