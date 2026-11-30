package com.orinan.api.domain.user.controller.v1.model;

public record UserLoginRequest(
        String email,
        String password
) {
}
