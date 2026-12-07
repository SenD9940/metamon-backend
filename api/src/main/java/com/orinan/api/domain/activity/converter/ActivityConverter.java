package com.orinan.api.domain.activity.converter;

import com.orinan.api.common.annotation.Converter;
import com.orinan.api.domain.activity.controller.model.ActivityResponse;
import com.orinan.db.activity.ActivityEntity;

import java.time.LocalDateTime;

@Converter
public class ActivityConverter {

    public ActivityEntity toEntity(Long workspaceId, ActivityEntity.Kind kind, String title, String detail) {
        return ActivityEntity.builder()
                .workspaceId(workspaceId)
                .kind(kind)
                .title(title)
                .detail(detail)
                .at(LocalDateTime.now())
                .build();
    }

    public ActivityResponse toResponse(ActivityEntity entity) {
        return new ActivityResponse(entity.getId(), entity.getWorkspaceId(), entity.getKind(),
                entity.getTitle(), entity.getDetail(), entity.getAt());
    }
}
