package com.orinan.api.domain.support.controller.model;

import com.orinan.db.support.TicketEntity;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TicketRequest(@NotBlank @Size(max = 80) String title, @NotNull TicketEntity.Category category,
                            @NotBlank @Size(max = 2000) String message) {
}
