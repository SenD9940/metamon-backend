package com.orinan.api.domain.metaad.business;

import com.orinan.api.common.annotation.Business;
import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.metaad.controller.model.MetaAdPublishingModels.Publish;
import com.orinan.api.domain.metaad.error.MetaAdPublishingErrorCode;
import com.orinan.api.domain.metaad.service.MetaAdDeploymentService;
import com.orinan.api.domain.platform.service.PlatformService;
import com.orinan.api.domain.studio.service.DraftService;
import com.orinan.api.domain.workspace.business.WorkspaceAccess;
import com.orinan.api.domain.workspace.error.WorkspaceErrorCode;
import com.orinan.api.domain.workspace.service.WorkspaceService;
import com.orinan.api.external.meta.error.MetaErrorCode;
import com.orinan.db.metaad.MetaAdDeploymentEntity;
import com.orinan.db.platform.Platform;
import com.orinan.db.platform.PlatformConnectionEntity;
import com.orinan.db.worksapce.enums.WorkspaceStatus;
import com.orinan.db.workspacemember.enums.WorkspaceMemberRole;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Currency;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;

import static com.orinan.db.metaad.MetaAdDeploymentEntity.State.*;

@Business
@RequiredArgsConstructor
public class MetaAdDeploymentStore {

    private static final Duration LEASE = Duration.ofMinutes(15);

    private final WorkspaceAccess access;
    private final WorkspaceService workspaces;
    private final PlatformService platforms;
    private final DraftService drafts;
    private final MetaAdDeploymentService deployments;

    public record Work(MetaAdDeploymentEntity ad, String key) {
    }

    @Transactional(readOnly = true)
    public PlatformConnectionEntity ownerConnection(String email, Long workspaceId) {
        var owner = access.requireMember(email, workspaceId);
        if (owner.getRole() != WorkspaceMemberRole.MASTER) throw new ApiException(WorkspaceErrorCode.ACCESS_DENIED);
        return connection(workspaceId);
    }

    @Transactional(readOnly = true)
    public List<MetaAdDeploymentEntity> list(String email, Long workspaceId) {
        access.requireMember(email, workspaceId);
        return deployments.list(workspaceId);
    }

    @Transactional
    public MetaAdDeploymentEntity enqueue(String email, Long workspaceId, Publish request, String verifiedAccount) {
        access.lockOwner(email, workspaceId);
        var account = connection(workspaceId);
        if (!verifiedAccount.equals(account.getExternalAccountId())) throw new ApiException(MetaErrorCode.RECONNECT_REQUIRED);
        budgetInMinorUnits(request.dailyBudget(), account.getCurrency());
        var draft = platforms.findMetaDraft(request.draftId(), workspaceId)
                .orElseThrow(() -> new ApiException(MetaAdPublishingErrorCode.DRAFT_NOT_FOUND));
        requireDestination(draft.getDestinationUrl());

        var existing = deployments.lockDraft(workspaceId, draft.getId());
        if (existing.isPresent() && existing.get().getState() != FAILED) return existing.get();

        var ad = existing.orElseGet(() -> MetaAdDeploymentEntity.builder()
                .workspaceId(workspaceId).localAdId(draft.getId()).build());
        var imageId = draft.getCreativeDraftId() == null ? null : drafts.findInWorkspace(draft.getCreativeDraftId(), workspaceId)
                .map(saved -> saved.getImageId()).orElse(null);
        ad.setImageId(imageId);
        ad.setAccountId(account.getExternalAccountId());
        ad.setPageId(request.pageId());
        ad.setCurrency(account.getCurrency());
        ad.setDailyBudget(request.dailyBudget());
        ad.setName(draft.getName());
        ad.setProductBrief(draft.getContent());
        ad.setDestinationUrl(draft.getDestinationUrl());
        ad.setState(QUEUED);
        ad.setLastError(null);
        ad.setLeaseKey(null);
        ad.setLeaseUntil(null);
        return deployments.save(ad);
    }

    @Transactional(readOnly = true)
    public PlatformConnectionEntity connectionFor(MetaAdDeploymentEntity ad) {
        workspaces.findByIdAndStatusWithThrow(ad.getWorkspaceId(), WorkspaceStatus.REGISTERED);
        var connection = connection(ad.getWorkspaceId());
        if (!connection.getExternalAccountId().equals(ad.getAccountId())) {
            throw new ApiException(MetaErrorCode.RECONNECT_REQUIRED);
        }
        return connection;
    }

    @Transactional
    public Optional<Work> claimManualEdit(String email, Long workspaceId, String accountId, String adId) {
        access.lockOwner(email, workspaceId);
        if (!accountId.equals(connection(workspaceId).getExternalAccountId())) throw new ApiException(MetaErrorCode.RECONNECT_REQUIRED);
        return deployments.lockByMetaAd(workspaceId, accountId, adId).map(ad -> {
            var now = Instant.now();
            if (ad.getState() != LIVE || leased(ad, now)) throw new ApiException(MetaAdPublishingErrorCode.AD_EDIT_BUSY);
            return lease(ad, now);
        });
    }

    @Transactional
    public Optional<Work> claimScheduled(Long id) {
        var now = Instant.now();
        var ad = deployments.lock(id).orElse(null);
        if (ad == null || leased(ad, now)) return Optional.empty();
        if (ad.getState() == BUILDING) {
            ad.setState(FAILED);
            ad.setLastError(MetaAdPublishingErrorCode.PUBLISH_INTERRUPTED.getDescription());
            return Optional.empty();
        }
        if (ad.getState() == QUEUED) ad.setState(BUILDING);
        if (!List.of(BUILDING, READY, REVIEWING, SWITCHING).contains(ad.getState())) return Optional.empty();
        return Optional.of(lease(ad, now));
    }

    @Transactional
    public Optional<Work> claimDaily(Long id, LocalDate day) {
        var now = Instant.now();
        var ad = deployments.lock(id).orElse(null);
        if (ad == null || ad.getState() != LIVE || leased(ad, now) || day.equals(ad.getLastCheckedDate())
                || ad.getActiveSince() == null) {
            return Optional.empty();
        }
        ad.setLastCheckedDate(day);
        return Optional.of(lease(ad, now));
    }

    @Transactional
    public MetaAdDeploymentEntity update(Work work, Consumer<MetaAdDeploymentEntity> change, boolean release) {
        var ad = deployments.lock(work.ad().getId()).orElseThrow();
        if (!work.key().equals(ad.getLeaseKey())) throw new ApiException(MetaAdPublishingErrorCode.PUBLISH_INTERRUPTED);
        change.accept(ad);
        if (release) {
            ad.setLeaseKey(null);
            ad.setLeaseUntil(null);
        }
        return ad;
    }

    public long budgetInMinorUnits(java.math.BigDecimal budget, String currency) {
        if (currency == null) throw new ApiException(MetaAdPublishingErrorCode.BUDGET_INVALID);
        try {
            int digits = Currency.getInstance(currency).getDefaultFractionDigits();
            if (digits < 0 || budget.signum() <= 0) throw new IllegalArgumentException();
            return budget.movePointRight(digits).longValueExact();
        } catch (IllegalArgumentException | ArithmeticException exception) {
            throw new ApiException(MetaAdPublishingErrorCode.BUDGET_INVALID);
        }
    }

    private boolean leased(MetaAdDeploymentEntity ad, Instant now) {
        return ad.getLeaseUntil() != null && ad.getLeaseUntil().isAfter(now);
    }

    private Work lease(MetaAdDeploymentEntity ad, Instant now) {
        var key = UUID.randomUUID().toString();
        ad.setLeaseKey(key);
        ad.setLeaseUntil(now.plus(LEASE));
        return new Work(ad, key);
    }

    private PlatformConnectionEntity connection(Long workspaceId) {
        var connection = platforms.connection(workspaceId, Platform.META)
                .filter(row -> row.getExternalAccountId() != null && row.getAccessToken() != null)
                .orElseThrow(() -> new ApiException(MetaErrorCode.NOT_CONNECTED));
        if (connection.getTokenExpiresAt() != null && !connection.getTokenExpiresAt().isAfter(LocalDateTime.now(ZoneOffset.UTC))) {
            throw new ApiException(MetaErrorCode.RECONNECT_REQUIRED);
        }
        return connection;
    }

    static void requireDestination(String url) {
        try {
            var uri = URI.create(url == null ? "" : url);
            if (uri.getHost() != null && uri.getUserInfo() == null
                    && ("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()))) return;
        } catch (IllegalArgumentException ignored) {
            // A valid destination is checked before any Meta write.
        }
        throw new ApiException(MetaAdPublishingErrorCode.DESTINATION_REQUIRED);
    }
}
