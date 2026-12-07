package com.orinan.api.domain.platform.controller.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public final class MetaConnectionModels {

    private MetaConnectionModels() {
    }

    public record Authorization(String authorizationUrl, String state) {
    }

    public record Exchange(@NotBlank @Pattern(regexp = "[0-9a-fA-F-]{36}") String state,
                           @NotBlank @Size(max = 4096) String code) {
    }

    public record SelectAccount(@NotNull @Positive Long flowId,
                                @NotBlank @Pattern(regexp = "act_[0-9]{1,32}") String accountId) {
    }

    public record Account(String id, String name, String currency) {
    }

    public record AccountOptions(Long flowId, List<Account> accounts, boolean truncated) {
    }

    public record AdsPage(List<Ad> records, String nextCursor) {
    }

    public record Ad(String id, String name, String status, String createdTime, String parentId) {
    }

    public record Spend(BigDecimal spend, String currency) {
    }
}
