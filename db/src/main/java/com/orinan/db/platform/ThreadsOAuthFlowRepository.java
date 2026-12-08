package com.orinan.db.platform;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ThreadsOAuthFlowRepository extends JpaRepository<ThreadsOAuthFlowEntity, Long> {
    Optional<ThreadsOAuthFlowEntity> findByWorkspaceId(Long workspaceId);
}
