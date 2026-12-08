package com.orinan.api.external.meta.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import tools.jackson.databind.JsonNode;

import java.math.BigDecimal;
import java.util.List;

public final class MetaGraphModels {

    private MetaGraphModels() {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Token(String accessToken, Long expiresIn) {
        @Override
        public String toString() {
            return "Meta token (expires in " + expiresIn + " seconds)";
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Account(String id, String name, String currency) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Ad(String id, String name, String effectiveStatus, String createdTime,
                     String campaignId, String adsetId) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Insight(BigDecimal spend, String accountCurrency) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AdvertisingPage(String id, String name, List<String> tasks) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Permission(String permission, String status) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AdDetails(String id, String accountId, String name, String configuredStatus, Creative creative) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Creative(String id, String objectStoryId, JsonNode objectStorySpec, JsonNode assetFeedSpec,
                           String productSetId, String urlTags) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AdDelivery(String accountId, String configuredStatus, String effectiveStatus, String name) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Performance(Long impressions, Long inlineLinkClicks, BigDecimal spend) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Page<T>(List<T> data, Paging paging) {
        public List<T> items() {
            return data == null ? List.of() : data;
        }

        public String nextCursor() {
            return paging == null || paging.next() == null || paging.cursors() == null ? null : paging.cursors().after();
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Paging(String next, Cursors cursors) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Cursors(String after) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ErrorEnvelope(GraphError error) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record GraphError(int code, String fbtraceId) {
    }
}
