package com.orinan.api.domain.naver.business;

import com.orinan.api.common.annotation.Business;
import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.activity.business.ActivityBusiness;
import com.orinan.api.domain.naver.error.NaverConnectionErrorCode;
import com.orinan.api.domain.naver.service.NaverCredentialService;
import com.orinan.api.domain.platform.controller.model.PlatformResponses;
import com.orinan.api.domain.platform.converter.PlatformConverter;
import com.orinan.api.domain.platform.service.PlatformService;
import com.orinan.api.domain.workspace.business.WorkspaceAccess;
import com.orinan.api.domain.workspace.error.WorkspaceErrorCode;
import com.orinan.api.external.naver.model.NaverCommerceModels.Credentials;
import com.orinan.api.external.naver.model.NaverCommerceModels.Token;
import com.orinan.db.activity.ActivityEntity;
import com.orinan.db.platform.NaverCredentialEntity;
import com.orinan.db.platform.Platform;
import com.orinan.db.platform.PlatformConnectionEntity;
import com.orinan.db.workspacemember.enums.WorkspaceMemberRole;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Business
@RequiredArgsConstructor
public class NaverConnectionStore {

    private final WorkspaceAccess access;
    private final NaverCredentialService credentials;
    private final PlatformService platforms;
    private final PlatformConverter converter;
    private final ActivityBusiness activities;

    @Transactional(readOnly = true)
    public void requireOwner(String email, Long workspaceId) {
        if (access.requireMember(email, workspaceId).getRole() != WorkspaceMemberRole.MASTER) {
            throw new ApiException(WorkspaceErrorCode.ACCESS_DENIED);
        }
    }

    @Transactional
    public PlatformResponses.Connection connect(String email, Long workspaceId, String name, Credentials verified, Token token) {
        var workspace = access.lockOwner(email, workspaceId).getWorkspaceEntity();
        var now = LocalDateTime.now();
        var credential = credentials.find(workspaceId)
                .orElseGet(() -> NaverCredentialEntity.builder().workspaceId(workspaceId).build());
        credential.setClientSecret(verified.clientSecret());
        credential.setRevision(UUID.randomUUID().toString());
        credentials.save(credential);

        var account = platforms.connection(workspaceId, Platform.NAVER)
                .orElseGet(() -> converter.toConnection(workspaceId, Platform.NAVER, name, now));
        account.setAccount(name);
        account.setExternalAccountId(verified.clientId());
        account.setCurrency("KRW");
        account.setLinkedAt(now);
        updateToken(account, token);
        workspace.setUpdatedAt(now);
        activities.record(workspaceId, ActivityEntity.Kind.CONNECTION, "네이버 스마트스토어 연결", name);
        return converter.toResponse(platforms.save(account));
    }

    @Transactional(readOnly = true)
    public Session session(String email, Long workspaceId) {
        access.requireMember(email, workspaceId);
        var credential = credentials.find(workspaceId)
                .orElseThrow(() -> new ApiException(NaverConnectionErrorCode.NOT_CONNECTED));
        var account = liveAccount(workspaceId);
        return new Session(credential.getRevision(), new Credentials(account.getExternalAccountId(), credential.getClientSecret()),
                account.getAccessToken(), account.getTokenExpiresAt());
    }

    @Transactional
    public void saveToken(String email, Long workspaceId, Session previous, Token token) {
        access.lockMember(email, workspaceId);
        var current = credentials.find(workspaceId)
                .filter(row -> row.getRevision().equals(previous.revision()))
                .orElseThrow(() -> new ApiException(NaverConnectionErrorCode.CONNECTION_CHANGED));
        var account = liveAccount(current.getWorkspaceId());
        updateToken(account, token);
    }

    @Transactional
    public void disconnect(String email, Long workspaceId) {
        var workspace = access.lockOwner(email, workspaceId).getWorkspaceEntity();
        var account = liveAccount(workspaceId);
        var credential = credentials.find(workspaceId)
                .orElseThrow(() -> new ApiException(NaverConnectionErrorCode.NOT_CONNECTED));
        credentials.delete(credential);
        platforms.delete(account);
        workspace.setUpdatedAt(LocalDateTime.now());
        activities.record(workspaceId, ActivityEntity.Kind.CONNECTION, "네이버 스마트스토어 연결 해제", account.getAccount());
    }

    private PlatformConnectionEntity liveAccount(Long workspaceId) {
        return platforms.connection(workspaceId, Platform.NAVER).filter(row -> row.getExternalAccountId() != null)
                .orElseThrow(() -> new ApiException(NaverConnectionErrorCode.NOT_CONNECTED));
    }

    private void updateToken(PlatformConnectionEntity account, Token token) {
        account.setAccessToken(token.accessToken());
        account.setTokenExpiresAt(LocalDateTime.now(ZoneOffset.UTC).plusSeconds(token.expiresIn()));
    }

    record Session(String revision, Credentials credentials, String token, LocalDateTime expiresAt) {
        boolean reusable() {
            return token != null && expiresAt != null && expiresAt.isAfter(LocalDateTime.now(ZoneOffset.UTC).plusSeconds(90));
        }

        @Override
        public String toString() {
            return "Naver Commerce session";
        }
    }
}
