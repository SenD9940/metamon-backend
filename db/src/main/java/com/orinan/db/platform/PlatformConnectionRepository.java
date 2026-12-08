package com.orinan.db.platform;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

public interface PlatformConnectionRepository extends JpaRepository<PlatformConnectionEntity, Long> {

    String ACTIVE_PLATFORM = "c.platform in :platforms and "
            + "(c.platform not in (com.orinan.db.platform.Platform.NAVER, com.orinan.db.platform.Platform.THREADS) "
            + "or c.externalAccountId is not null)";

    @Query("select c from PlatformConnectionEntity c "
            + "where (:workspaceId is null or c.workspaceId = :workspaceId) and " + ACTIVE_PLATFORM)
    Page<PlatformConnectionEntity> listSupported(@Param("workspaceId") Long workspaceId,
            @Param("platforms") Set<Platform> platforms, Pageable pageable);

    Optional<PlatformConnectionEntity> findByWorkspaceIdAndPlatform(Long workspaceId, Platform platform);

    @Modifying
    @Query("""
            delete from PlatformConnectionEntity c
            where c.platform = com.orinan.db.platform.Platform.THREADS
              and c.externalAccountId = :accountId and c.linkedAt < :before
            """)
    void revokeThreads(@Param("accountId") String accountId, @Param("before") LocalDateTime before);

    @Query("select count(c) from PlatformConnectionEntity c where " + ACTIVE_PLATFORM)
    long countConnections(@Param("platforms") Set<Platform> platforms);

    @Query("select count(distinct c.platform) from PlatformConnectionEntity c where " + ACTIVE_PLATFORM)
    long countPlatforms(@Param("platforms") Set<Platform> platforms);
}
