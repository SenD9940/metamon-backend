package com.orinan.api.domain.studio.controller;

import com.orinan.api.common.api.Api;
import com.orinan.api.domain.studio.business.DraftBusiness;
import com.orinan.api.domain.studio.controller.model.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workspaces/{workspaceId}/drafts")
@RequiredArgsConstructor
public class DraftApiController {

    private final DraftBusiness draftBusiness;

    @GetMapping
    public Api<List<DraftResponse>> list(@AuthenticationPrincipal String email, @PathVariable Long workspaceId) {
        return Api.OK(draftBusiness.list(email, workspaceId));
    }

    @PostMapping("/preview")
    public Api<DraftPreviewResponse> preview(@AuthenticationPrincipal String email, @PathVariable Long workspaceId,
                                     @Valid @RequestBody DraftPreviewRequest request) {
        return Api.OK(draftBusiness.preview(email, workspaceId, request));
    }

    @GetMapping("/images/{imageId}")
    public ResponseEntity<byte[]> image(@AuthenticationPrincipal String email, @PathVariable Long workspaceId,
                                        @PathVariable Long imageId) {
        return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).cacheControl(CacheControl.noStore())
                .body(draftBusiness.image(email, workspaceId, imageId));
    }

    @PostMapping
    public Api<DraftResponse> save(@AuthenticationPrincipal String email, @PathVariable Long workspaceId,
                                   @Valid @RequestBody DraftRequest request) {
        return Api.OK(draftBusiness.save(email, workspaceId, request));
    }
}
