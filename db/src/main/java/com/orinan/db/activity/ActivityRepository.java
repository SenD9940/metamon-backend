package com.orinan.db.activity;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ActivityRepository extends JpaRepository<ActivityEntity, Long> {

    @Query("""
            select a from ActivityEntity a
            where (:workspaceId is null or a.workspaceId = :workspaceId)
              and (:kind is null or a.kind = :kind)
            """)
    Page<ActivityEntity> search(@Param("workspaceId") Long workspaceId,
                                @Param("kind") ActivityEntity.Kind kind, Pageable pageable);
}
