package com.orinan.api.domain.token.controller;

import lombok.Builder;

@Builder
public record AccessTokenResponse(
        String accessToken
) {
}
