package com.orinan.api.domain.platform.converter;

import com.orinan.api.common.annotation.Converter;
import com.orinan.api.domain.platform.controller.model.MetaConnectionModels;
import com.orinan.api.external.meta.model.MetaGraphModels;
import com.orinan.db.platform.MetaOAuthFlowEntity;

import java.time.LocalDateTime;

@Converter
public class MetaConnectionConverter {

    public MetaOAuthFlowEntity toFlow(Long workspaceId, Long ownerId, String stateHash, LocalDateTime expiresAt) {
        return MetaOAuthFlowEntity.builder().workspaceId(workspaceId).userId(ownerId)
                .stateHash(stateHash).expiresAt(expiresAt).build();
    }

    public MetaConnectionModels.Account toAccount(MetaGraphModels.Account account) {
        return new MetaConnectionModels.Account(account.id(), displayName(account.name(), account.id(), 200), account.currency());
    }

    public MetaConnectionModels.Ad toAd(MetaGraphModels.Ad ad) {
        String parentId = ad.adsetId() == null ? ad.campaignId() : ad.adsetId();
        return new MetaConnectionModels.Ad(ad.id(), displayName(ad.name(), ad.id(), 250),
                ad.effectiveStatus(), ad.createdTime(), parentId);
    }

    private String displayName(String name, String id, int maxLength) {
        if (name == null || name.isBlank()) return id;
        return name.substring(0, name.offsetByCodePoints(0, Math.min(maxLength, name.codePointCount(0, name.length()))));
    }
}
