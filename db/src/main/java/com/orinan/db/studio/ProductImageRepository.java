package com.orinan.db.studio;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ProductImageRepository extends JpaRepository<ProductImageEntity, Long> {

    interface Summary {
        Long getId();
        String getName();
        LocalDateTime getCreatedAt();
    }

    @Query("""
            select image.id as id, image.name as name, image.createdAt as createdAt from ProductImageEntity image
            where image.workspaceId = :workspaceId order by image.id desc
            """)
    List<Summary> findSummaries(Long workspaceId);

    Optional<ProductImageEntity> findByIdAndWorkspaceId(Long id, Long workspaceId);
}
