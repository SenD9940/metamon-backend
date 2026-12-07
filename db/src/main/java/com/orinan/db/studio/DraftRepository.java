package com.orinan.db.studio;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DraftRepository extends JpaRepository<DraftEntity, Long> {
    List<DraftEntity> findByWorkspaceIdOrderByIdDesc(Long workspaceId);
    Page<DraftEntity> findByWorkspaceId(Long workspaceId, Pageable pageable);
    Optional<DraftEntity> findByIdAndWorkspaceId(Long id, Long workspaceId);
    Optional<DraftEntity> findByWorkspaceIdAndImageId(Long workspaceId, Long imageId);

}
