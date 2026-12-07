package com.orinan.api.domain.admin.controller;

import com.orinan.api.common.api.Api;
import com.orinan.api.common.api.PageResponse;
import com.orinan.api.domain.activity.controller.model.ActivityResponse;
import com.orinan.api.domain.admin.business.AdminBusiness;
import com.orinan.api.domain.admin.controller.model.AdminModels;
import com.orinan.api.domain.billing.controller.model.PaymentResponse;
import com.orinan.api.domain.platform.controller.model.PlatformResponses;
import com.orinan.api.domain.studio.controller.model.DraftResponse;
import com.orinan.api.domain.support.controller.model.TicketResponse;
import com.orinan.api.domain.user.controller.model.UserResponse;
import com.orinan.api.domain.workspaceinvitation.controller.model.WorkspaceInvitationResponse;
import com.orinan.api.domain.workspacemember.controller.model.WorkspaceMemberResponse;
import com.orinan.db.activity.ActivityEntity;
import com.orinan.db.platform.Platform;
import com.orinan.db.platform.PlatformRecordEntity.Kind;
import com.orinan.db.user.enums.UserRole;
import com.orinan.db.user.enums.UserStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminApiController {

    private final AdminBusiness adminBusiness;

    @GetMapping("/dashboard")
    public Api<AdminModels.Dashboard> dashboard(@RequestParam(defaultValue = "7") int days) {
        return Api.OK(adminBusiness.dashboard(days));
    }

    @GetMapping("/users")
    public Api<PageResponse<UserResponse>> users(@RequestParam(required = false) UserRole role,
            @RequestParam(required = false) UserStatus status, @RequestParam(required = false) @Size(max = 254) String search,
            Pageable pageable) {
        return Api.OK(adminBusiness.users(role, status, search, page(pageable)));
    }

    @GetMapping("/users/{id}")
    public Api<AdminModels.UserDetail> user(@PathVariable Long id) {
        return Api.OK(adminBusiness.user(id));
    }

    @PutMapping("/users/{id}")
    public Api<AdminModels.UserDetail> updateUser(@AuthenticationPrincipal String email, @PathVariable Long id,
                                                 @Valid @RequestBody AdminModels.UpdateUser request) {
        return Api.OK(adminBusiness.updateUser(email, id, request));
    }

    @GetMapping("/settings")
    public Api<AdminModels.Settings> settings(@AuthenticationPrincipal String email) {
        return Api.OK(adminBusiness.settings(email));
    }

    @PutMapping("/settings")
    public Api<AdminModels.Settings> updateSettings(@AuthenticationPrincipal String email, @Valid @RequestBody AdminModels.Settings request) {
        return Api.OK(adminBusiness.updateSettings(email, request));
    }

    @GetMapping("/workspaces")
    public Api<PageResponse<AdminModels.WorkspaceRow>> workspaces(@RequestParam(required = false) Long workspaceId,
            @RequestParam(required = false) @Size(max = 100) String search, Pageable pageable) {
        pageable = page(pageable);
        return Api.OK(adminBusiness.workspaces(workspaceId, search, pageable));
    }

    @GetMapping("/team")
    public Api<PageResponse<WorkspaceMemberResponse>> team(@RequestParam(required = false) Long workspaceId,
            Pageable pageable) {
        pageable = page(pageable);
        return Api.OK(adminBusiness.members(workspaceId, pageable));
    }

    @GetMapping("/invitations")
    public Api<PageResponse<WorkspaceInvitationResponse>> invitations(@RequestParam(required = false) Long workspaceId,
            Pageable pageable) {
        pageable = page(pageable);
        return Api.OK(adminBusiness.invitations(workspaceId, pageable));
    }

    @GetMapping("/connections")
    public Api<PageResponse<PlatformResponses.Connection>> connections(@RequestParam(required = false) Long workspaceId,
            Pageable pageable) {
        pageable = page(pageable);
        return Api.OK(adminBusiness.connections(workspaceId, pageable));
    }

    @GetMapping("/records")
    public Api<PageResponse<PlatformResponses.Record>> records(@RequestParam(required = false) Long workspaceId,
            @RequestParam(required = false) Platform platform, @RequestParam(required = false) Kind kind,
            @RequestParam(required = false) @Size(max = 100) String search, Pageable pageable) {
        pageable = page(pageable);
        return Api.OK(adminBusiness.records(workspaceId, platform, kind, search, pageable));
    }

    @GetMapping("/activity")
    public Api<PageResponse<ActivityResponse>> activity(@RequestParam(required = false) Long workspaceId,
            @RequestParam(required = false) ActivityEntity.Kind kind, Pageable pageable) {
        pageable = page(pageable);
        return Api.OK(adminBusiness.activity(workspaceId, kind, pageable));
    }

    @GetMapping("/payments")
    public Api<PageResponse<PaymentResponse>> payments(@RequestParam(required = false) Long workspaceId,
            Pageable pageable) {
        pageable = page(pageable);
        return Api.OK(adminBusiness.payments(workspaceId, pageable));
    }

    @GetMapping("/drafts")
    public Api<PageResponse<DraftResponse>> drafts(@RequestParam(required = false) Long workspaceId,
            Pageable pageable) {
        pageable = page(pageable);
        return Api.OK(adminBusiness.drafts(workspaceId, pageable));
    }

    @GetMapping("/tickets")
    public Api<PageResponse<TicketResponse>> tickets(@RequestParam(required = false) Long workspaceId,
            Pageable pageable) {
        pageable = page(pageable);
        return Api.OK(adminBusiness.tickets(workspaceId, pageable));
    }


    @PutMapping("/tickets/{id}/answer")
    public Api<TicketResponse> answer(@PathVariable Long id, @Valid @RequestBody AdminModels.Answer request) {
        return Api.OK(adminBusiness.answer(id, request));
    }

    private Pageable page(Pageable pageable) {
        return PageRequest.of(pageable.getPageNumber(), Math.min(pageable.getPageSize(), 100),
                Sort.by(Sort.Direction.DESC, "id"));
    }
}
