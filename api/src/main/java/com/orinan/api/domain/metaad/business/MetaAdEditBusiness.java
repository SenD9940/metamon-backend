package com.orinan.api.domain.metaad.business;

import com.orinan.api.common.annotation.Business;
import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.metaad.controller.model.MetaAdEditModels;
import com.orinan.api.domain.metaad.converter.MetaAdEditConverter;
import com.orinan.api.domain.metaad.error.MetaAdPublishingErrorCode;
import com.orinan.api.domain.studio.service.DraftImageService;
import com.orinan.api.domain.studio.service.DraftService;
import com.orinan.api.external.meta.client.MetaGraphClient;
import com.orinan.api.external.meta.model.MetaGraphModels.AdDetails;
import com.orinan.db.platform.PlatformConnectionEntity;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.node.ObjectNode;

import java.time.LocalDateTime;
import java.util.Objects;

@Business
@RequiredArgsConstructor
public class MetaAdEditBusiness {

    private final MetaGraphClient graph;
    private final MetaAdDeploymentStore store;
    private final MetaAdEditConverter converter;
    private final DraftImageService images;
    private final DraftService drafts;

    private record CreativeChange(String id, Long imageId) {
    }

    public MetaAdEditModels.Ad get(String email, Long workspaceId, String adId) {
        var account = store.ownerConnection(email, workspaceId);
        return converter.toResponse(details(account, adId));
    }

    public MetaAdEditModels.Ad edit(String email, Long workspaceId, String adId, MetaAdEditModels.Edit request) {
        var account = store.ownerConnection(email, workspaceId);
        var token = account.getAccessToken();
        if (!graph.canManageAds(token)) throw new ApiException(MetaAdPublishingErrorCode.REAUTHORIZE);
        var work = store.claimManualEdit(email, workspaceId, account.getExternalAccountId(), adId).orElse(null);
        boolean released = false;
        try {
            var ad = details(account, adId);
            String name = request.name().trim();
            String status = request.status();
            if (status != null && !canChangeStatus(ad.configuredStatus())) {
                throw new ApiException(MetaAdPublishingErrorCode.AD_EDIT_UNSUPPORTED);
            }
            var creative = request.creative();
            var change = creative == null ? null : updateCreative(account, workspaceId, ad, name, creative);
            graph.editAd(token, adId, name.equals(ad.name()) ? null : name,
                    Objects.equals(status, ad.configuredStatus()) ? null : status, change == null ? null : change.id());
            if (work != null) {
                store.update(work, row -> {
                    if (creative != null) {
                        row.setDestinationUrl(creative.destinationUrl().trim());
                        row.setHeadline(creative.headline().trim());
                        row.setPrimaryText(creative.primaryText().trim());
                        if (change.imageId() != null) row.setImageId(change.imageId());
                    }
                }, true);
                released = true;
            }
            return converter.toResponse(details(account, adId));
        } finally {
            if (work != null && !released) store.update(work, row -> {}, true);
        }
    }

    private AdDetails details(PlatformConnectionEntity account, String adId) {
        if (adId == null || !adId.matches("[0-9]{1,32}")) {
            throw new ApiException(MetaAdPublishingErrorCode.AD_NOT_FOUND);
        }
        var ad = graph.adDetails(account.getAccessToken(), adId);
        if (!adId.equals(ad.id()) || !account.getExternalAccountId().equals("act_" + ad.accountId())) {
            throw new ApiException(MetaAdPublishingErrorCode.AD_NOT_FOUND);
        }
        return ad;
    }

    private CreativeChange updateCreative(PlatformConnectionEntity account, Long workspaceId, AdDetails ad, String name,
                                  MetaAdEditModels.CreativeEdit creative) {
        var story = converter.editableStory(ad.creative());
        if (story == null || !canChangeStatus(ad.configuredStatus())) {
            throw new ApiException(MetaAdPublishingErrorCode.AD_EDIT_UNSUPPORTED);
        }
        if (!creative.id().equals(ad.creative().id())) throw new ApiException(MetaAdPublishingErrorCode.AD_EDIT_STALE);
        var destination = creative.destinationUrl().trim();
        MetaAdDeploymentStore.requireDestination(destination);
        var link = (ObjectNode) story.path("link_data");
        link.put("name", creative.headline().trim());
        link.put("message", creative.primaryText().trim());
        link.put("link", destination);
        if (link.path("call_to_action").path("value") instanceof ObjectNode button && button.has("link")) {
            button.put("link", destination);
        }
        Long imageId = null;
        if (creative.studioDraftId() != null) {
            imageId = drafts.findInWorkspace(creative.studioDraftId(), workspaceId)
                    .map(draft -> draft.getImageId()).orElseThrow(() -> new ApiException(MetaAdPublishingErrorCode.DRAFT_NOT_FOUND));
            var bytes = images.findVisibleImage(imageId, workspaceId, null, LocalDateTime.now());
            var hash = graph.uploadImage(account.getAccessToken(), account.getExternalAccountId(), bytes);
            link.put("image_hash", hash);
            link.remove("image_crops");
            link.remove("picture");
        }
        var creativeName = name.substring(0, name.offsetByCodePoints(0, Math.min(100, name.codePointCount(0, name.length()))));
        var id = graph.createCreativeFromStory(account.getAccessToken(), account.getExternalAccountId(),
                creativeName, story, ad.creative().urlTags());
        return new CreativeChange(id, imageId);
    }

    private boolean canChangeStatus(String configuredStatus) {
        return "ACTIVE".equals(configuredStatus) || "PAUSED".equals(configuredStatus);
    }
}
