package com.orinan.api.domain.support.controller.model;

import com.orinan.db.support.TicketEntity;
import java.time.LocalDateTime;

public record TicketResponse(Long id, Long workspaceId, String title, TicketEntity.Category category,
                             String message, TicketEntity.Status status, LocalDateTime at,
                             String answer, LocalDateTime answeredAt) {
}
