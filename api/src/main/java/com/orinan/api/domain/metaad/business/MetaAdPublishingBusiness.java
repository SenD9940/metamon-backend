package com.orinan.api.domain.metaad.business;

import com.orinan.api.common.annotation.Business;
import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.metaad.controller.model.MetaAdPublishingModels.Deployment;
import com.orinan.api.domain.metaad.controller.model.MetaAdPublishingModels.Publish;
import com.orinan.api.domain.metaad.converter.MetaAdPublishingConverter;
import com.orinan.api.domain.metaad.error.MetaAdPublishingErrorCode;
import com.orinan.api.external.meta.client.MetaGraphClient;
import com.orinan.api.external.meta.model.MetaGraphModels.AdvertisingPage;
import com.orinan.db.platform.PlatformConnectionEntity;
import lombok.RequiredArgsConstructor;

import java.util.LinkedHashMap;
import java.util.List;

@Business
@RequiredArgsConstructor
public class MetaAdPublishingBusiness {

    private final MetaAdDeploymentStore store;
    private final MetaGraphClient graph;
    private final MetaAdPublishingConverter converter;

    public List<Deployment> deployments(String email, Long workspaceId) {
        return store.list(email, workspaceId).stream().map(converter::toResponse).toList();
    }

    public List<AdvertisingPage> pages(String email, Long workspaceId) {
        return allowedPages(store.ownerConnection(email, workspaceId));
    }

    public Deployment publish(String email, Long workspaceId, Publish request) {
        var account = store.ownerConnection(email, workspaceId);
        if (allowedPages(account).stream().noneMatch(page -> page.id().equals(request.pageId()))) {
            throw new ApiException(MetaAdPublishingErrorCode.PAGE_UNAVAILABLE);
        }
        return converter.toResponse(store.enqueue(email, workspaceId, request, account.getExternalAccountId()));
    }

    private List<AdvertisingPage> allowedPages(PlatformConnectionEntity account) {
        var token = account.getAccessToken();
        if (!graph.canManageAds(token)) throw new ApiException(MetaAdPublishingErrorCode.REAUTHORIZE);
        var pages = new LinkedHashMap<String, AdvertisingPage>();
        String after = null;
        for (int i = 0; i < 5; i++) {
            var page = graph.managedPages(token, after);
            for (var option : page.items()) {
                if (option.id() != null && option.id().matches("[0-9]{1,32}") && option.tasks() != null
                        && (option.tasks().contains("ADVERTISE") || option.tasks().contains("MANAGE"))) {
                    pages.putIfAbsent(option.id(), option);
                }
            }
            after = page.nextCursor();
            if (after == null) break;
        }
        if (pages.isEmpty()) throw new ApiException(MetaAdPublishingErrorCode.PAGE_UNAVAILABLE);
        return List.copyOf(pages.values());
    }
}
