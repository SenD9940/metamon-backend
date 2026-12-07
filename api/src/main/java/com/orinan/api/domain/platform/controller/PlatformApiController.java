package com.orinan.api.domain.platform.controller;

import com.orinan.api.common.api.Api;
import com.orinan.api.common.api.PageResponse;
import com.orinan.api.domain.platform.business.PlatformBusiness;
import com.orinan.api.domain.platform.controller.model.PlatformRequests;
import com.orinan.api.domain.platform.controller.model.PlatformResponses;
import com.orinan.db.platform.Platform;
import com.orinan.db.platform.PlatformRecordEntity.Kind;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workspaces/{workspaceId}/platforms")
@RequiredArgsConstructor
public class PlatformApiController {

    private final PlatformBusiness platformBusiness;

    @GetMapping
    public Api<List<PlatformResponses.Connection>> connections(@AuthenticationPrincipal String email, @PathVariable Long workspaceId) {
        return Api.OK(platformBusiness.connections(email, workspaceId));
    }

    @PutMapping("/{platform}/connection")
    public Api<PlatformResponses.Connection> connect(@AuthenticationPrincipal String email, @PathVariable Long workspaceId,
            @PathVariable Platform platform, @Valid @RequestBody PlatformRequests.Connection request) {
        return Api.OK(platformBusiness.connect(email, workspaceId, platform, request));
    }

    @DeleteMapping("/{platform}/connection")
    public Api<Void> disconnect(@AuthenticationPrincipal String email, @PathVariable Long workspaceId, @PathVariable Platform platform) {
        platformBusiness.disconnect(email, workspaceId, platform);
        return Api.OK(null);
    }

    @GetMapping("/{platform}/records")
    public Api<PageResponse<PlatformResponses.Record>> records(@AuthenticationPrincipal String email, @PathVariable Long workspaceId,
            @PathVariable Platform platform, @RequestParam(required = false) Kind kind,
            @RequestParam(required = false) @Size(max = 100) String search, @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size) {
        return Api.OK(platformBusiness.records(email, workspaceId, platform, kind, search,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "at", "id"))));
    }

    @GetMapping("/totals")
    public Api<List<PlatformResponses.Totals>> totals(@AuthenticationPrincipal String email, @PathVariable Long workspaceId,
            @RequestParam(required = false) Platform platform) {
        return Api.OK(platformBusiness.totals(email, workspaceId, platform));
    }

    @PostMapping("/threads/mock-posts")
    public Api<PlatformResponses.Record> post(@AuthenticationPrincipal String email, @PathVariable Long workspaceId,
            @Valid @RequestBody PlatformRequests.Post request) {
        return Api.OK(platformBusiness.mockPost(email, workspaceId, request));
    }

    @PostMapping("/meta/campaigns")
    public Api<PlatformResponses.Record> campaign(@AuthenticationPrincipal String email, @PathVariable Long workspaceId,
            @Valid @RequestBody PlatformRequests.Campaign request) {
        return Api.OK(platformBusiness.campaign(email, workspaceId, request));
    }

    @PostMapping("/meta/ad-sets")
    public Api<PlatformResponses.Record> adSet(@AuthenticationPrincipal String email, @PathVariable Long workspaceId,
            @Valid @RequestBody PlatformRequests.AdSet request) {
        return Api.OK(platformBusiness.adSet(email, workspaceId, request));
    }

    @PostMapping("/meta/ads")
    public Api<PlatformResponses.Record> ad(@AuthenticationPrincipal String email, @PathVariable Long workspaceId,
            @Valid @RequestBody PlatformRequests.Ad request) {
        return Api.OK(platformBusiness.ad(email, workspaceId, request));
    }
}
