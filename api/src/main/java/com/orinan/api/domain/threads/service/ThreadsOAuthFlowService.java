package com.orinan.api.domain.threads.service;

import com.orinan.db.platform.ThreadsOAuthFlowEntity;
import com.orinan.db.platform.ThreadsOAuthFlowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ThreadsOAuthFlowService {

    private final ThreadsOAuthFlowRepository repository;

    public Optional<ThreadsOAuthFlowEntity> find(Long workspaceId) {
        return repository.findByWorkspaceId(workspaceId);
    }

    public void save(ThreadsOAuthFlowEntity flow) {
        repository.save(flow);
    }

    public void delete(ThreadsOAuthFlowEntity flow) {
        repository.delete(flow);
    }
}
