package com.orinan.api.domain.platform.business;

import com.orinan.api.common.annotation.Business;
import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.activity.business.ActivityBusiness;
import com.orinan.api.domain.platform.controller.model.MetaConnectionModels;
import com.orinan.api.domain.platform.controller.model.PlatformResponses;
import com.orinan.api.domain.platform.converter.MetaConnectionConverter;
import com.orinan.api.domain.platform.converter.PlatformConverter;
import com.orinan.api.domain.platform.service.MetaOAuthFlowService;
import com.orinan.api.domain.platform.service.PlatformService;
import com.orinan.api.domain.workspace.business.WorkspaceAccess;
import com.orinan.api.domain.workspace.error.WorkspaceErrorCode;
import com.orinan.api.external.meta.error.MetaErrorCode;
import com.orinan.api.external.meta.model.MetaGraphModels.Token;
import com.orinan.db.activity.ActivityEntity;
import com.orinan.db.crypto.SearchHashEncoder;
import com.orinan.db.platform.MetaOAuthFlowEntity;
import com.orinan.db.platform.Platform;
import com.orinan.db.platform.PlatformConnectionEntity;
import com.orinan.db.workspacemember.enums.WorkspaceMemberRole;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Business
@RequiredArgsConstructor
public class MetaConnectionStore {

    private final WorkspaceAccess workspaceAccess;
    private final MetaOAuthFlowService flows;
    private final PlatformService platforms;
    private final MetaConnectionConverter metaConverter;
    private final PlatformConverter platformConverter;
    private final ActivityBusiness activityBusiness;
    private final SearchHashEncoder searchHashEncoder;

    @Transactional
    public void start(String email, Long workspaceId, String state) {
        var owner = workspaceAccess.lockOwner(email, workspaceId);
        workspaceAccess.requireActive(owner.getWorkspaceEntity());
        flows.save(metaConverter.toFlow(workspaceId, owner.getUserEntity().getId(), searchHashEncoder.encode(state), nowUtc().plusMinutes(15)));
    }

    @Transactional
    public Long claim(String email, Long workspaceId, String state) {
        var owner = workspaceAccess.lockOwner(email, workspaceId);
        workspaceAccess.requireActive(owner.getWorkspaceEntity());
        var flow = flows.lockByState(searchHashEncoder.encode(state), workspaceId, owner.getUserEntity().getId());
        if (flow.isClaimed() || !flow.getExpiresAt().isAfter(nowUtc())) {
            throw new ApiException(MetaErrorCode.OAUTH_SESSION_INVALID);
        }
        flow.setClaimed(true);
        return flow.getId();
    }

    @Transactional
    public void authorize(String email, Long workspaceId, Long flowId, Token token) {
        var owner = workspaceAccess.lockOwner(email, workspaceId);
        workspaceAccess.requireActive(owner.getWorkspaceEntity());
        var flow = flows.lock(flowId, workspaceId, owner.getUserEntity().getId());
        var now = nowUtc();
        if (!flow.isClaimed() || flow.getAccessToken() != null || !flow.getExpiresAt().isAfter(now)) {
            throw new ApiException(MetaErrorCode.OAUTH_SESSION_INVALID);
        }
        flow.setAccessToken(token.accessToken());
        flow.setTokenExpiresAt(token.expiresIn() == null || token.expiresIn() <= 0 ? null : now.plusSeconds(token.expiresIn()));
        flow.setExpiresAt(now.plusMinutes(10));
    }

    @Transactional(readOnly = true)
    public MetaOAuthFlowEntity authorized(String email, Long workspaceId, Long flowId) {
        var owner = workspaceAccess.requireMember(email, workspaceId);
        if (owner.getRole() != WorkspaceMemberRole.MASTER) throw new ApiException(WorkspaceErrorCode.ACCESS_DENIED);
        workspaceAccess.requireActive(owner.getWorkspaceEntity());
        var flow = flows.find(flowId, workspaceId, owner.getUserEntity().getId());
        requireUsableFlow(flow);
        return flow;
    }

    @Transactional
    public PlatformResponses.Connection link(String email, Long workspaceId, Long flowId, MetaConnectionModels.Account account) {
        var owner = workspaceAccess.lockOwner(email, workspaceId);
        var workspace = owner.getWorkspaceEntity();
        workspaceAccess.requireActive(workspace);
        var flow = flows.lock(flowId, workspaceId, owner.getUserEntity().getId());
        requireUsableFlow(flow);

        var now = LocalDateTime.now();
        var connection = platforms.connection(workspaceId, Platform.META)
                .orElseGet(() -> platformConverter.toConnection(workspaceId, Platform.META, account.name(), now));
        connection.setAccount(account.name());
        connection.setExternalAccountId(account.id());
        connection.setCurrency(account.currency());
        connection.setAccessToken(flow.getAccessToken());
        connection.setTokenExpiresAt(flow.getTokenExpiresAt());
        connection.setLinkedAt(now);
        workspace.setUpdatedAt(now);
        var response = platformConverter.toResponse(platforms.save(connection));
        flows.delete(flow);
        activityBusiness.record(workspaceId, ActivityEntity.Kind.CONNECTION, "Meta 광고 계정 연결", account.name());
        return response;
    }

    @Transactional(readOnly = true)
    public PlatformConnectionEntity connection(String email, Long workspaceId) {
        workspaceAccess.requireMember(email, workspaceId);
        var connection = platforms.connection(workspaceId, Platform.META)
                .filter(row -> row.getExternalAccountId() != null && row.getAccessToken() != null)
                .orElseThrow(() -> new ApiException(MetaErrorCode.NOT_CONNECTED));
        if (connection.getTokenExpiresAt() != null && !connection.getTokenExpiresAt().isAfter(nowUtc())) {
            throw new ApiException(MetaErrorCode.RECONNECT_REQUIRED);
        }
        return connection;
    }

    private void requireUsableFlow(MetaOAuthFlowEntity flow) {
        var now = nowUtc();
        if (flow.getAccessToken() == null || !flow.getExpiresAt().isAfter(now)
                || (flow.getTokenExpiresAt() != null && !flow.getTokenExpiresAt().isAfter(now))) {
            throw new ApiException(MetaErrorCode.OAUTH_SESSION_INVALID);
        }
    }

    private LocalDateTime nowUtc() {
        return LocalDateTime.now(ZoneOffset.UTC);
    }
}
