package com.orinan.api.domain.studio.controller.model;

import org.springframework.http.MediaType;

import java.time.LocalDateTime;

public final class ProductImageModels {

    private ProductImageModels() {
    }

    public record Summary(Long id, String name, LocalDateTime createdAt) {
    }

    public record Image(byte[] data, MediaType contentType) {
    }
}
