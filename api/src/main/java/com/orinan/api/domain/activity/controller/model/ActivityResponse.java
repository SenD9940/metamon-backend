package com.orinan.api.domain.activity.controller.model;

import com.orinan.db.activity.ActivityEntity;
import java.time.LocalDateTime;

public record ActivityResponse(Long id, Long workspaceId, ActivityEntity.Kind kind,
                               String title, String detail, LocalDateTime at) {
}
