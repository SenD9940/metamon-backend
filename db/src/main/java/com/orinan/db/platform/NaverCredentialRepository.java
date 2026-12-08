package com.orinan.db.platform;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NaverCredentialRepository extends JpaRepository<NaverCredentialEntity, Long> {
    Optional<NaverCredentialEntity> findByWorkspaceId(Long workspaceId);
}
