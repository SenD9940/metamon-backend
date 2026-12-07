package com.orinan.api.domain.activity.service;

import com.orinan.db.activity.ActivityEntity;
import com.orinan.db.activity.ActivityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ActivityService {

    private final ActivityRepository activityRepository;

    public void save(ActivityEntity entity) {
        activityRepository.save(entity);
    }

    public Page<ActivityEntity> search(Long workspaceId, ActivityEntity.Kind kind, Pageable pageable) {
        return activityRepository.search(workspaceId, kind, pageable);
    }
}
