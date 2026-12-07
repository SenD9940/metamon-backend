package com.orinan.api.domain.platform.converter;

import com.orinan.api.common.annotation.Converter;
import com.orinan.api.domain.platform.controller.model.PlatformResponses;
import com.orinan.api.domain.platform.controller.model.PlatformRequests;
import com.orinan.db.platform.Platform;
import com.orinan.db.platform.PlatformConnectionEntity;
import com.orinan.db.platform.PlatformRecordEntity;
import com.orinan.db.platform.PlatformRecordEntity.Kind;
import com.orinan.db.platform.PlatformRecordRepository;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Converter
public class PlatformConverter {

    public PlatformConnectionEntity toConnection(Long workspaceId, Platform platform, String account, LocalDateTime now) {
        return PlatformConnectionEntity.builder().workspaceId(workspaceId).platform(platform)
                .account(account.trim()).linkedAt(now).build();
    }

    public PlatformResponses.Connection toResponse(PlatformConnectionEntity entity) {
        return new PlatformResponses.Connection(entity.getId(), entity.getWorkspaceId(), entity.getPlatform(),
                entity.getAccount(), entity.getLinkedAt(), entity.getExternalAccountId() == null,
                entity.getExternalAccountId(), entity.getCurrency(), entity.getTokenExpiresAt() == null ? null
                        : entity.getTokenExpiresAt().toInstant(ZoneOffset.UTC));
    }

    public PlatformResponses.Record toResponse(PlatformRecordEntity entity) {
        return new PlatformResponses.Record(entity.getId(), entity.getWorkspaceId(), entity.getPlatform(),
                entity.getKind(), entity.getName(), entity.getStatus(), entity.getAmount(), entity.getContent(),
                entity.getParentId(), entity.getObjective(), entity.getDailyBudget(), entity.getRegion(),
                entity.getPlacement(), entity.getStartDate(), entity.getEndDate(), entity.getHeadline(),
                entity.getDestinationUrl(), entity.getCreativeDraftId(), entity.getAt());
    }

    public PlatformResponses.Totals toResponse(PlatformRecordRepository.Totals totals) {
        return new PlatformResponses.Totals(totals.getPlatform(), totals.getKind(), totals.getRecordCount(), totals.getAmount());
    }

    public PlatformRecordEntity toPost(Long workspaceId, String input) {
        var content = input.trim();
        var firstLine = content.lines().findFirst().orElseThrow();
        var name = firstLine.substring(0, firstLine.offsetByCodePoints(0, Math.min(80, firstLine.codePointCount(0, firstLine.length()))));
        return PlatformRecordEntity.builder().workspaceId(workspaceId).platform(Platform.THREADS).kind(Kind.POST)
                .name(name).status("목업 발행").content(content).at(LocalDateTime.now()).build();
    }

    public PlatformRecordEntity toDraft(Long workspaceId, PlatformRequests.Campaign request) {
        return draft(workspaceId, Kind.CAMPAIGN, request.name()).objective(request.objective()).build();
    }

    public PlatformRecordEntity toDraft(Long workspaceId, PlatformRequests.AdSet request) {
        return draft(workspaceId, Kind.AD_SET, request.name()).parentId(request.campaignId()).dailyBudget(request.dailyBudget())
                .region(optionalText(request.region())).placement(request.placement()).startDate(request.startDate())
                .endDate(request.endDate()).build();
    }

    public PlatformRecordEntity toDraft(Long workspaceId, PlatformRequests.Ad request) {
        return draft(workspaceId, Kind.AD, request.name()).parentId(request.adSetId()).headline(request.headline().trim())
                .content(request.content().trim()).destinationUrl(optionalText(request.destinationUrl())).creativeDraftId(request.creativeDraftId()).build();
    }

    private String optionalText(String input) {
        return input == null || input.isBlank() ? null : input.trim();
    }

    private PlatformRecordEntity.PlatformRecordEntityBuilder<?, ?> draft(Long workspaceId, Kind kind, String name) {
        return PlatformRecordEntity.builder().workspaceId(workspaceId).platform(Platform.META).kind(kind)
                .name(name.trim()).status("초안").at(LocalDateTime.now());
    }
}
