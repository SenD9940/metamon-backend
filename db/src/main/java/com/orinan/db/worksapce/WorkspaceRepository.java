package com.orinan.db.worksapce;

import com.orinan.db.worksapce.enums.WorkspaceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WorkspaceRepository extends JpaRepository<WorkspaceEntity, Long> {

    Optional<WorkspaceEntity> findFirstByIdAndStatus(Long id, WorkspaceStatus status);
}
