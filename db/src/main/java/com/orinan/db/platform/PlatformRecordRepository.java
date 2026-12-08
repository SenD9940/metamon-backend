package com.orinan.db.platform;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface PlatformRecordRepository extends JpaRepository<PlatformRecordEntity, Long> {

    Optional<PlatformRecordEntity> findByIdAndWorkspaceIdAndPlatformAndKindAndStatus(Long id, Long workspaceId,
            Platform platform, PlatformRecordEntity.Kind kind, String status);

    boolean existsByWorkspaceIdAndPlatform(Long workspaceId, Platform platform);

    Optional<PlatformRecordEntity> findByIdAndWorkspaceIdAndPlatformAndKind(
            Long id, Long workspaceId, Platform platform, PlatformRecordEntity.Kind kind);

    @Query("""
            select r from PlatformRecordEntity r
            where (:workspaceId is null or r.workspaceId = :workspaceId)
              and (:platform is null or r.platform = :platform) and r.platform in :platforms
              and (:kind is null or r.kind = :kind)
              and (r.status = '초안' or not exists (select c.id from PlatformConnectionEntity c
                   where c.workspaceId = r.workspaceId and c.platform = r.platform and c.externalAccountId is not null))
              and (:search is null or locate(lower(:search), lower(r.name)) > 0
                   or locate(lower(:search), lower(r.status)) > 0)
            """)
    Page<PlatformRecordEntity> search(@Param("workspaceId") Long workspaceId, @Param("platform") Platform platform,
            @Param("platforms") Set<Platform> platforms, @Param("kind") PlatformRecordEntity.Kind kind,
            @Param("search") String search, Pageable pageable);

    interface Totals {
        Platform getPlatform();
        PlatformRecordEntity.Kind getKind();
        long getRecordCount();
        long getAmount();
    }

    @Query("""
            select r.platform as platform, r.kind as kind, count(r) as recordCount, coalesce(sum(r.amount), 0) as amount
            from PlatformRecordEntity r
            where r.workspaceId = :workspaceId and (:platform is null or r.platform = :platform) and r.platform in :platforms
              and exists (select c.id from PlatformConnectionEntity c
                          where c.workspaceId = r.workspaceId and c.platform = r.platform
                            and (c.externalAccountId is null or r.status = '초안'))
            group by r.platform, r.kind
            """)
    List<Totals> totals(@Param("workspaceId") Long workspaceId, @Param("platform") Platform platform,
            @Param("platforms") Set<Platform> platforms);
}
