package com.orinan.api.domain.activity.business;

import com.orinan.api.common.annotation.Business;
import com.orinan.api.common.api.PageResponse;
import com.orinan.api.domain.activity.controller.model.ActivityResponse;
import com.orinan.api.domain.activity.converter.ActivityConverter;
import com.orinan.api.domain.activity.service.ActivityService;
import com.orinan.api.domain.workspace.business.WorkspaceAccess;
import com.orinan.db.activity.ActivityEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

@Business
@RequiredArgsConstructor
public class ActivityBusiness {

    private final ActivityService activityService;
    private final ActivityConverter activityConverter;
    private final WorkspaceAccess workspaceAccess;

    public void record(Long workspaceId, ActivityEntity.Kind kind, String title, String detail) {
        activityService.save(activityConverter.toEntity(workspaceId, kind, title, detail));
    }

    @Transactional(readOnly = true)
    public PageResponse<ActivityResponse> list(String email, Long workspaceId, ActivityEntity.Kind kind, Pageable pageable) {
        workspaceAccess.requireMember(email, workspaceId);
        return PageResponse.from(activityService.search(workspaceId, kind, pageable).map(activityConverter::toResponse));
    }
}
