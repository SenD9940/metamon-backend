package com.orinan.api.domain.user.controller.model;

public record UserLoginRequest(
        String email,
        String password
) {
}
