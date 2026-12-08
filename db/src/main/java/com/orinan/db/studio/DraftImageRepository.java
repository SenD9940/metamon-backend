package com.orinan.db.studio;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface DraftImageRepository extends JpaRepository<DraftImageEntity, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<DraftImageEntity> findByIdAndWorkspaceIdAndCreatedBy(Long id, Long workspaceId, Long createdBy);

    @Query("""
            select image.imageData from DraftImageEntity image
            where image.id = :id and image.workspaceId = :workspaceId
              and (image.expiresAt is null or (image.createdBy = :userId and image.expiresAt > :now))
            """)
    Optional<byte[]> findVisibleImage(@Param("id") Long id, @Param("workspaceId") Long workspaceId,
                                      @Param("userId") Long userId, @Param("now") LocalDateTime now);

    @Query("select image.productImageId from DraftImageEntity image where image.id = :id and image.workspaceId = :workspaceId")
    Optional<Long> findProductImageId(Long id, Long workspaceId);

    @Modifying
    @Query("delete from DraftImageEntity image where image.expiresAt <= :now")
    void deleteExpired(@Param("now") LocalDateTime now);
}
