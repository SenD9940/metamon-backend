package com.orinan.api.domain.token.controller.v1.model;

import lombok.Builder;

@Builder
public record AccessTokenResponse(
        String accessToken
) {
}
