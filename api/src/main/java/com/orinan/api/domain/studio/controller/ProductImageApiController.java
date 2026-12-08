package com.orinan.api.domain.studio.controller;

import com.orinan.api.common.api.Api;
import com.orinan.api.domain.studio.business.ProductImageBusiness;
import com.orinan.api.domain.studio.controller.model.ProductImageModels;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/workspaces/{workspaceId}/drafts/product-images")
@RequiredArgsConstructor
public class ProductImageApiController {

    private final ProductImageBusiness business;

    @GetMapping
    public Api<List<ProductImageModels.Summary>> list(@AuthenticationPrincipal String email, @PathVariable Long workspaceId) {
        return Api.OK(business.list(email, workspaceId));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Api<ProductImageModels.Summary> add(@AuthenticationPrincipal String email, @PathVariable Long workspaceId,
                                                @RequestParam MultipartFile file) {
        return Api.OK(business.add(email, workspaceId, file));
    }

    @GetMapping("/{id}")
    public ResponseEntity<byte[]> image(@AuthenticationPrincipal String email, @PathVariable Long workspaceId, @PathVariable Long id) {
        var image = business.image(email, workspaceId, id);
        return ResponseEntity.ok().contentType(image.contentType()).cacheControl(CacheControl.noStore()).body(image.data());
    }
}
