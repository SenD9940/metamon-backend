package com.orinan.api.domain.metaad.controller;

import com.orinan.api.common.api.Api;
import com.orinan.api.domain.metaad.business.MetaAdPublishingBusiness;
import com.orinan.api.domain.metaad.controller.model.MetaAdPublishingModels.Deployment;
import com.orinan.api.domain.metaad.controller.model.MetaAdPublishingModels.Publish;
import com.orinan.api.external.meta.model.MetaGraphModels.AdvertisingPage;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workspaces/{workspaceId}/platforms/meta/publishing")
@RequiredArgsConstructor
public class MetaAdPublishingApiController {

    private final MetaAdPublishingBusiness business;

    @GetMapping("/pages")
    public Api<List<AdvertisingPage>> pages(@AuthenticationPrincipal String email, @PathVariable Long workspaceId) {
        return Api.OK(business.pages(email, workspaceId));
    }

    @GetMapping
    public Api<List<Deployment>> list(@AuthenticationPrincipal String email, @PathVariable Long workspaceId) {
        return Api.OK(business.deployments(email, workspaceId));
    }

    @PostMapping
    public Api<Deployment> publish(@AuthenticationPrincipal String email, @PathVariable Long workspaceId,
                                   @Valid @RequestBody Publish request) {
        return Api.OK(business.publish(email, workspaceId, request));
    }
}
