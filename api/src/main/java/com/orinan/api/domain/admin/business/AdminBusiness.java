package com.orinan.api.domain.admin.business;

import com.orinan.api.common.annotation.Business;
import com.orinan.api.common.api.PageResponse;
import com.orinan.api.common.code.ApiCode;
import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.activity.business.ActivityBusiness;
import com.orinan.api.domain.activity.controller.model.ActivityResponse;
import com.orinan.api.domain.activity.converter.ActivityConverter;
import com.orinan.api.domain.activity.service.ActivityService;
import com.orinan.api.domain.admin.controller.model.AdminModels;
import com.orinan.api.domain.admin.converter.AdminConverter;
import com.orinan.api.domain.admin.service.AdminService;
import com.orinan.api.domain.billing.controller.model.PaymentResponse;
import com.orinan.api.domain.billing.converter.PaymentConverter;
import com.orinan.api.domain.billing.service.PaymentService;
import com.orinan.api.domain.platform.controller.model.PlatformResponses;
import com.orinan.api.domain.platform.converter.PlatformConverter;
import com.orinan.api.domain.platform.service.PlatformService;
import com.orinan.api.domain.studio.controller.model.DraftResponse;
import com.orinan.api.domain.studio.converter.DraftConverter;
import com.orinan.api.domain.studio.service.DraftService;
import com.orinan.api.domain.support.controller.model.TicketResponse;
import com.orinan.api.domain.support.converter.TicketConverter;
import com.orinan.api.domain.support.service.TicketService;
import com.orinan.api.domain.user.controller.model.UserResponse;
import com.orinan.api.domain.token.service.RefreshTokenService;
import com.orinan.api.domain.user.converter.UserConverter;
import com.orinan.api.domain.user.service.UserService;
import com.orinan.api.domain.workspaceinvitation.controller.model.WorkspaceInvitationResponse;
import com.orinan.api.domain.workspaceinvitation.converter.WorkspaceInvitationConverter;
import com.orinan.api.domain.workspacemember.controller.model.WorkspaceMemberResponse;
import com.orinan.api.domain.workspacemember.converter.WorkspaceMemberConverter;
import com.orinan.api.domain.workspacemember.service.WorkspaceMemberService;
import com.orinan.db.activity.ActivityEntity;
import com.orinan.db.crypto.SearchHashEncoder;
import com.orinan.db.platform.Platform;
import com.orinan.db.platform.PlatformRecordEntity.Kind;
import com.orinan.db.support.TicketEntity;
import com.orinan.db.user.enums.UserRole;
import com.orinan.db.user.enums.UserStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Business
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Transactional(readOnly = true)
public class AdminBusiness {

    private final AdminService adminService;
    private final AdminConverter adminConverter;
    private final UserService userService;
    private final RefreshTokenService refreshTokenService;
    private final UserConverter userConverter;
    private final WorkspaceMemberService workspaceMemberService;
    private final WorkspaceMemberConverter workspaceMemberConverter;
    private final WorkspaceInvitationConverter workspaceInvitationConverter;
    private final SearchHashEncoder searchHashEncoder;
    private final PlatformService platformService;
    private final PlatformConverter platformConverter;
    private final ActivityService activityService;
    private final ActivityConverter activityConverter;
    private final ActivityBusiness activityBusiness;
    private final PaymentService paymentService;
    private final PaymentConverter paymentConverter;
    private final DraftService draftService;
    private final DraftConverter draftConverter;
    private final TicketService ticketService;
    private final TicketConverter ticketConverter;

    public AdminModels.Dashboard dashboard(int days) {
        if (days != 7 && days != 14) {
            throw new ApiException(ApiCode.BAD_REQUEST, "조회 기간은 7일 또는 14일이어야 합니다.");
        }
        var now = LocalDateTime.now();
        var start = now.toLocalDate().minusDays(days - 1L);
        var counts = adminService.signups(start.atStartOfDay(), now.toLocalDate().plusDays(1).atStartOfDay()).stream()
                .collect(Collectors.toMap(day -> day.getSignupDay(), day -> day.getTotal()));
        List<AdminModels.SignupDay> signups = IntStream.range(0, days).mapToObj(start::plusDays)
                .map(day -> new AdminModels.SignupDay(day, counts.getOrDefault(day, 0L))).toList();
        return new AdminModels.Dashboard(adminService.countUsers(), adminService.countRegisteredUsers(),
                adminService.countWorkspaces(), adminService.countActiveWorkspaces(now), adminService.countPendingWorkspaces(),
                platformService.countConnections(), platformService.countPlatforms(), ticketService.count(),
                ticketService.countReceived(), signups);
    }

    public PageResponse<UserResponse> users(UserRole role, UserStatus status, String query, Pageable pageable) {
        var search = query == null || query.isBlank() ? null : query.trim();
        var emailHash = search == null ? null : searchHashEncoder.encode(search);
        return PageResponse.from(adminService.users(role, status, search, emailHash, pageable).map(userConverter::toResponse));
    }

    public AdminModels.UserDetail user(Long id) {
        var user = userService.findByUserIdWithThrow(id);
        return adminConverter.toUserDetail(user, workspaceMemberService.countOwned(user));
    }

    @Transactional
    public AdminModels.UserDetail updateUser(String email, Long id, AdminModels.UpdateUser request) {
        var user = userService.lockById(id);
        if (user.getEmailSearchHash().equals(searchHashEncoder.encode(email))) {
            throw new ApiException(ApiCode.FORBIDDEN, "자신의 관리자 권한이나 등록 상태는 변경할 수 없습니다.");
        }
        if (user.getRole() != request.role() || user.getStatus() != request.status()) {
            var now = LocalDateTime.now();
            if (user.getStatus() != request.status()) {
                user.setUnRegisteredAt(request.status() == UserStatus.UNREGISTERED ? now : null);
            }
            user.setRole(request.role());
            user.setStatus(request.status());
            user.setUpdatedAt(now);
            userService.update(user);
            refreshTokenService.expireForUser(user.getId());
            activityBusiness.record(null, ActivityEntity.Kind.USER, "회원 권한 및 상태 수정", user.getName());
        }
        return adminConverter.toUserDetail(user, workspaceMemberService.countOwned(user));
    }

    public AdminModels.Settings settings(String email) {
        return adminConverter.toSettings(userService.findByEmailSearchHashWithThrow(searchHashEncoder.encode(email)));
    }

    @Transactional
    public AdminModels.Settings updateSettings(String email, AdminModels.Settings request) {
        if (!Set.of(5, 8, 15).contains(request.pageSize())) {
            throw new ApiException(ApiCode.BAD_REQUEST, "페이지 크기는 5, 8, 15 중 하나여야 합니다.");
        }
        var user = userService.lockByEmailSearchHash(searchHashEncoder.encode(email));
        user.setShowRecentActivity(request.showRecentActivity());
        user.setAdminPageSize(request.pageSize());
        return adminConverter.toSettings(userService.update(user));
    }

    public PageResponse<AdminModels.WorkspaceRow> workspaces(Long workspaceId, String search, Pageable pageable) {
        return PageResponse.from(adminService.workspaces(workspaceId, search, pageable)
                .map(workspace -> adminConverter.toWorkspaceRow(workspace, workspaceMemberService.findOwner(workspace).orElse(null),
                        adminService.countMembers(workspace.getId()))));
    }

    public PageResponse<WorkspaceMemberResponse> members(Long workspaceId, Pageable pageable) {
        return PageResponse.from(adminService.members(workspaceId, pageable).map(workspaceMemberConverter::toResponse));
    }

    public PageResponse<WorkspaceInvitationResponse> invitations(Long workspaceId, Pageable pageable) {
        return PageResponse.from(adminService.invitations(workspaceId, pageable).map(workspaceInvitationConverter::toResponse));
    }

    public PageResponse<PlatformResponses.Connection> connections(Long workspaceId, Pageable pageable) {
        return PageResponse.from(platformService.connections(workspaceId, pageable).map(platformConverter::toResponse));
    }

    public PageResponse<PlatformResponses.Record> records(Long workspaceId, Platform platform, Kind kind, String search, Pageable pageable) {
        return PageResponse.from(platformService.records(workspaceId, platform, kind, search, pageable).map(platformConverter::toResponse));
    }

    public PageResponse<ActivityResponse> activity(Long workspaceId, ActivityEntity.Kind kind, Pageable pageable) {
        return PageResponse.from(activityService.search(workspaceId, kind, pageable).map(activityConverter::toResponse));
    }

    public PageResponse<PaymentResponse> payments(Long workspaceId, Pageable pageable) {
        return PageResponse.from(paymentService.page(workspaceId, pageable).map(paymentConverter::toResponse));
    }

    public PageResponse<DraftResponse> drafts(Long workspaceId, Pageable pageable) {
        return PageResponse.from(draftService.page(workspaceId, pageable).map(draftConverter::toResponse));
    }

    public PageResponse<TicketResponse> tickets(Long workspaceId, Pageable pageable) {
        return PageResponse.from(ticketService.page(workspaceId, pageable).map(ticketConverter::toResponse));
    }

    @Transactional
    public TicketResponse answer(Long id, AdminModels.Answer request) {
        var ticket = ticketService.lock(id).orElseThrow(() -> new ApiException(ApiCode.NOT_FOUND, "문의를 찾을 수 없습니다."));
        ticket.setAnswer(request.answer().trim());
        ticket.setAnsweredAt(LocalDateTime.now());
        ticket.setStatus(TicketEntity.Status.ANSWERED);
        activityBusiness.record(ticket.getWorkspaceId(), ActivityEntity.Kind.SUPPORT, "지원 문의 답변", ticket.getTitle());
        return ticketConverter.toResponse(ticketService.save(ticket));
    }
}
