package com.orinan.api.domain.threads.controller.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public final class ThreadsModels {

    public static final String STATE_PATTERN = "[0-9a-fA-F]{8}(?:-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}";

    private ThreadsModels() {
    }

    public record Authorization(String authorizationUrl, String state) {
    }

    public record Exchange(@NotBlank @Pattern(regexp = STATE_PATTERN) String state, @NotBlank @Size(max = 4096) String code) {
        @Override
        public String toString() {
            return "Threads OAuth exchange";
        }
    }

    public record Content(@NotBlank @Size(max = 2000) String text) {
        @Override
        public String toString() {
            return "Threads post content";
        }
    }

    public record Post(String id, String text, String mediaType, String publishedAt, String permalink) {
    }

    public record PostPage(List<Post> posts, String nextCursor) {
    }

    public record Published(String id) {
    }

    public record DeletionReceipt(String url, String confirmationCode) {
    }
}
