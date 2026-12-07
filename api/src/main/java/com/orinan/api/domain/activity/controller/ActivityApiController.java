package com.orinan.api.domain.activity.controller;

import com.orinan.api.common.api.Api;
import com.orinan.api.common.api.PageResponse;
import com.orinan.api.domain.activity.business.ActivityBusiness;
import com.orinan.api.domain.activity.controller.model.ActivityResponse;
import com.orinan.db.activity.ActivityEntity;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workspaces/{workspaceId}/activity")
@RequiredArgsConstructor
public class ActivityApiController {

    private final ActivityBusiness activityBusiness;

    @GetMapping
    public Api<PageResponse<ActivityResponse>> list(@AuthenticationPrincipal String email, @PathVariable Long workspaceId,
            @RequestParam(required = false) ActivityEntity.Kind kind, @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) int size) {
        return Api.OK(activityBusiness.list(email, workspaceId, kind,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"))));
    }
}
