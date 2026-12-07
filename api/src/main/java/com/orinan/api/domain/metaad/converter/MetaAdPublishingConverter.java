package com.orinan.api.domain.metaad.converter;

import com.orinan.api.common.annotation.Converter;
import com.orinan.api.domain.metaad.controller.model.MetaAdPublishingModels.Deployment;
import com.orinan.db.metaad.MetaAdDeploymentEntity;

@Converter
public class MetaAdPublishingConverter {

    public Deployment toResponse(MetaAdDeploymentEntity ad) {
        return new Deployment(ad.getId(), ad.getLocalAdId(), ad.getAccountId(), ad.getDailyBudget(), ad.getCurrency(),
                ad.getActiveAdId(), ad.getCandidateAdId(), ad.getState(), ad.getCountry(), ad.getOptimizationGoal(),
                ad.getPlacement(), ad.getCallToAction(), ad.getHeadline(), ad.getActiveSince(), ad.getLastCheckedDate(),
                ad.getLastImpressions(), ad.getLastLinkClicks(), ad.getLastSpend(), ad.getLastError());
    }
}
