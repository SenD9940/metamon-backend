package com.orinan.api.domain.threads.business;

import com.orinan.api.common.annotation.Business;
import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.activity.business.ActivityBusiness;
import com.orinan.api.domain.platform.controller.model.PlatformResponses;
import com.orinan.api.domain.platform.converter.PlatformConverter;
import com.orinan.api.domain.platform.service.PlatformService;
import com.orinan.api.domain.threads.error.ThreadsConnectionErrorCode;
import com.orinan.api.domain.threads.service.ThreadsOAuthFlowService;
import com.orinan.api.domain.workspace.business.WorkspaceAccess;
import com.orinan.api.domain.workspace.error.WorkspaceErrorCode;
import com.orinan.api.external.threads.client.ThreadsSignedRequest.Event;
import com.orinan.api.external.threads.error.ThreadsApiErrorCode;
import com.orinan.api.external.threads.model.ThreadsApiModels.Profile;
import com.orinan.api.external.threads.model.ThreadsApiModels.Token;
import com.orinan.db.activity.ActivityEntity;
import com.orinan.db.crypto.SearchHashEncoder;
import com.orinan.db.platform.Platform;
import com.orinan.db.platform.PlatformConnectionEntity;
import com.orinan.db.platform.ThreadsOAuthFlowEntity;
import com.orinan.db.workspacemember.enums.WorkspaceMemberRole;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Objects;

@Business
@RequiredArgsConstructor
public class ThreadsConnectionStore {

    private final WorkspaceAccess access;
    private final ThreadsOAuthFlowService flows;
    private final PlatformService platforms;
    private final PlatformConverter converter;
    private final ActivityBusiness activities;
    private final SearchHashEncoder hashes;

    @Transactional
    public void start(String email, Long workspaceId, String state) {
        var owner = access.lockOwner(email, workspaceId);
        var flow = flows.find(workspaceId).orElseGet(() -> ThreadsOAuthFlowEntity.builder().workspaceId(workspaceId).build());
        flow.setUserId(owner.getUserEntity().getId());
        flow.setStateHash(stateHash(state));
        flow.setExpiresAt(now().plusMinutes(15));
        flow.setClaimed(false);
        flows.save(flow);
    }

    @Transactional
    public void claim(String email, Long workspaceId, String state) {
        var owner = access.lockOwner(email, workspaceId);
        var flow = requireFlow(workspaceId, owner.getUserEntity().getId(), state, false);
        flow.setClaimed(true);
    }

    @Transactional
    public PlatformResponses.Connection link(String email, Long workspaceId, String state, Profile profile, Token token) {
        var owner = access.lockOwner(email, workspaceId);
        var userId = owner.getUserEntity().getId();
        var flow = requireFlow(workspaceId, userId, state, true);
        var now = now();
        var account = platforms.connection(workspaceId, Platform.THREADS)
                .orElseGet(() -> converter.toConnection(workspaceId, Platform.THREADS, profile.username(), now));
        account.setAccount("@" + profile.username());
        account.setLinkedAt(now);
        account.setExternalAccountId(profile.id());
        account.setAuthorizedUserId(userId);
        setToken(account, token, now);
        owner.getWorkspaceEntity().setUpdatedAt(LocalDateTime.now());
        flows.delete(flow);
        activities.record(workspaceId, ActivityEntity.Kind.CONNECTION, "Threads 계정 연결", "Threads");
        return converter.toResponse(platforms.save(account));
    }

    @Transactional(readOnly = true)
    public PlatformConnectionEntity session(String email, Long workspaceId) {
        var member = access.requireMember(email, workspaceId);
        var account = authorizedAccount(workspaceId, member.getUserEntity().getId(), member.getRole());
        if (account.getTokenExpiresAt() == null || !account.getTokenExpiresAt().isAfter(now())) {
            throw new ApiException(ThreadsApiErrorCode.RECONNECT_REQUIRED);
        }
        return account;
    }

    @Transactional
    public PlatformConnectionEntity refresh(String email, Long workspaceId, PlatformConnectionEntity previous, Token token) {
        var owner = access.lockOwner(email, workspaceId);
        var current = authorizedAccount(workspaceId, owner.getUserEntity().getId(), owner.getRole());
        requireSameConnection(previous, current);
        if (Objects.equals(previous.getAccessToken(), current.getAccessToken())) {
            setToken(current, token, now());
        }
        return current;
    }

    @Transactional(readOnly = true)
    public void verifyBeforePublish(String email, Long workspaceId, PlatformConnectionEntity previous) {
        requireSameConnection(previous, session(email, workspaceId));
    }

    @Transactional
    public void disconnect(String email, Long workspaceId) {
        var workspace = access.lockOwner(email, workspaceId).getWorkspaceEntity();
        platforms.connection(workspaceId, Platform.THREADS).ifPresent(platforms::delete);
        flows.find(workspaceId).ifPresent(flows::delete);
        workspace.setUpdatedAt(LocalDateTime.now());
        activities.record(workspaceId, ActivityEntity.Kind.CONNECTION, "Threads 계정 연결 해제", "Threads");
    }

    @Transactional
    public void revoke(Event event) {
        platforms.revokeThreads(event.accountId(), event.issuedAt().plusSeconds(1));
    }

    private ThreadsOAuthFlowEntity requireFlow(Long workspaceId, Long userId, String state, boolean claimed) {
        var hash = stateHash(state);
        return flows.find(workspaceId).filter(flow -> userId.equals(flow.getUserId()) && hash.equals(flow.getStateHash())
                        && flow.isClaimed() == claimed && flow.getExpiresAt().isAfter(now()))
                .orElseThrow(() -> new ApiException(ThreadsConnectionErrorCode.OAUTH_SESSION_INVALID));
    }

    private PlatformConnectionEntity authorizedAccount(Long workspaceId, Long userId, WorkspaceMemberRole role) {
        if (role != WorkspaceMemberRole.MASTER) throw new ApiException(WorkspaceErrorCode.ACCESS_DENIED);
        var account = platforms.connection(workspaceId, Platform.THREADS)
                .filter(row -> row.getExternalAccountId() != null && row.getAccessToken() != null)
                .orElseThrow(() -> new ApiException(ThreadsConnectionErrorCode.NOT_CONNECTED));
        if (!userId.equals(account.getAuthorizedUserId())) throw new ApiException(ThreadsApiErrorCode.RECONNECT_REQUIRED);
        return account;
    }

    private void requireSameConnection(PlatformConnectionEntity before, PlatformConnectionEntity after) {
        if (!before.getId().equals(after.getId()) || !before.getLinkedAt().equals(after.getLinkedAt())
                || !before.getExternalAccountId().equals(after.getExternalAccountId())) {
            throw new ApiException(ThreadsConnectionErrorCode.CONNECTION_CHANGED);
        }
    }

    private void setToken(PlatformConnectionEntity account, Token token, LocalDateTime now) {
        account.setAccessToken(token.accessToken());
        account.setTokenExpiresAt(now.plusSeconds(token.expiresIn()));
    }

    private String stateHash(String state) {
        return hashes.encode("threads-oauth:" + state);
    }

    private LocalDateTime now() {
        return LocalDateTime.now(ZoneOffset.UTC);
    }
}
