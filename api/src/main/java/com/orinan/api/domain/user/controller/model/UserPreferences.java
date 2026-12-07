package com.orinan.api.domain.user.controller.model;

import jakarta.validation.constraints.NotNull;

public record UserPreferences(@NotNull Boolean emailUpdates, @NotNull Boolean weeklyDigest) {
}
