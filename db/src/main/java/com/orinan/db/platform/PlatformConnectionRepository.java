package com.orinan.db.platform;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PlatformConnectionRepository extends JpaRepository<PlatformConnectionEntity, Long> {

    List<PlatformConnectionEntity> findByWorkspaceIdOrderById(Long workspaceId);

    Page<PlatformConnectionEntity> findByWorkspaceId(Long workspaceId, Pageable pageable);

    Optional<PlatformConnectionEntity> findByWorkspaceIdAndPlatform(Long workspaceId, Platform platform);

    @Query("select count(distinct c.platform) from PlatformConnectionEntity c")
    long countPlatforms();
}
