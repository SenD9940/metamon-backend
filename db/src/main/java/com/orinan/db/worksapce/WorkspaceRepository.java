package com.orinan.db.worksapce;

import com.orinan.db.worksapce.enums.WorkspaceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface WorkspaceRepository extends JpaRepository<WorkspaceEntity, Long> {

    Optional<WorkspaceEntity> findFirstByIdAndStatus(Long id, WorkspaceStatus status);

    @Query("""
            select w from WorkspaceEntity w where (:workspaceId is null or w.id = :workspaceId)
              and (:search is null or locate(lower(:search), lower(w.name)) > 0)
            """)
    Page<WorkspaceEntity> search(@Param("workspaceId") Long workspaceId, @Param("search") String search, Pageable pageable);

    long countByStatus(WorkspaceStatus status);

    long countByStatusAndPassExpiresAtAfter(WorkspaceStatus status, LocalDateTime now);

    long countByStatusAndPassExpiresAtIsNull(WorkspaceStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<WorkspaceEntity> findByIdAndStatus(Long id, WorkspaceStatus status);
}
