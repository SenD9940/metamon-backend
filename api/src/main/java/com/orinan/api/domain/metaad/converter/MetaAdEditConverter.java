package com.orinan.api.domain.metaad.converter;

import com.orinan.api.common.annotation.Converter;
import com.orinan.api.domain.metaad.controller.model.MetaAdEditModels;
import com.orinan.api.external.meta.model.MetaGraphModels.AdDetails;
import com.orinan.api.external.meta.model.MetaGraphModels.Creative;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;

@Converter
public class MetaAdEditConverter {

    public MetaAdEditModels.Ad toResponse(AdDetails ad) {
        var story = editableStory(ad.creative());
        var link = story == null ? null : story.path("link_data");
        var creative = link == null ? null : new MetaAdEditModels.LinkCreative(ad.creative().id(),
                link.path("name").asString(""), link.path("message").asString(""), link.path("link").asString(""));
        return new MetaAdEditModels.Ad(ad.id(), ad.name(), ad.configuredStatus(), creative);
    }

    public ObjectNode editableStory(Creative creative) {
        if (creative == null || creative.id() == null || creative.objectStoryId() != null
                || creative.productSetId() != null || hasData(creative.assetFeedSpec())
                || !(creative.objectStorySpec() instanceof ObjectNode story)) return null;
        var linkData = story.path("link_data");
        var button = linkData.path("call_to_action").path("value");
        if (!linkData.isObject() || story.path("page_id").asString("").isBlank()
                || linkData.path("link").asString("").isBlank() || linkData.path("image_hash").asString("").isBlank()
                || hasData(linkData.path("child_attachments"))
                || (hasData(button) && button.path("link").asString("").isBlank())) return null;
        return story.deepCopy();
    }

    private boolean hasData(JsonNode node) {
        return node != null && !node.isMissingNode() && !node.isNull() && !node.isEmpty();
    }
}
