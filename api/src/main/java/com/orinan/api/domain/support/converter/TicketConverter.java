package com.orinan.api.domain.support.converter;

import com.orinan.api.common.annotation.Converter;
import com.orinan.api.domain.support.controller.model.TicketRequest;
import com.orinan.api.domain.support.controller.model.TicketResponse;
import com.orinan.db.support.TicketEntity;
import java.time.LocalDateTime;

@Converter
public class TicketConverter {

    public TicketEntity toEntity(Long workspaceId, TicketRequest request) {
        return TicketEntity.builder().workspaceId(workspaceId).title(request.title().trim())
                .category(request.category()).message(request.message().trim())
                .status(TicketEntity.Status.RECEIVED).at(LocalDateTime.now()).build();
    }

    public TicketResponse toResponse(TicketEntity entity) {
        return new TicketResponse(entity.getId(), entity.getWorkspaceId(), entity.getTitle(), entity.getCategory(),
                entity.getMessage(), entity.getStatus(), entity.getAt(), entity.getAnswer(), entity.getAnsweredAt());
    }
}
