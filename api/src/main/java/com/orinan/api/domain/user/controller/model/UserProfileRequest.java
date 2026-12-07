package com.orinan.api.domain.user.controller.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserProfileRequest(@NotBlank @Size(max = 100) String name) {
}
