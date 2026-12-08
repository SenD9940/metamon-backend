package com.orinan.api.external.threads.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

public final class ThreadsApiModels {

    private ThreadsApiModels() {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ShortToken(String accessToken, String userId) {
        @Override
        public String toString() {
            return "Threads short-lived token";
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Token(String accessToken, Long expiresIn) {
        @Override
        public String toString() {
            return "Threads long-lived token";
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Profile(String id, String username) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Published(String id) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Post(String id, String text, String mediaType, String timestamp, String permalink) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record PostPage(List<Post> data, Paging paging) {
        public List<Post> items() {
            return data == null ? List.of() : data;
        }

        public String nextCursor(String previous) {
            if (paging == null || paging.next() == null || paging.next().isBlank() || paging.cursors() == null) return null;
            var after = paging.cursors().after();
            return after == null || after.isBlank() || after.equals(previous) ? null : after;
        }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Paging(String next, Cursors cursors) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Cursors(String after) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record ErrorResponse(Error error) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Error(Integer code) {
    }
}
