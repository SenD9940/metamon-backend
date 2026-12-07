package com.orinan.db.platform;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

public interface MetaOAuthFlowRepository extends JpaRepository<MetaOAuthFlowEntity, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<MetaOAuthFlowEntity> findByStateHashAndWorkspaceIdAndUserId(String stateHash, Long workspaceId, Long userId);

    Optional<MetaOAuthFlowEntity> findByIdAndWorkspaceIdAndUserId(Long id, Long workspaceId, Long userId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<MetaOAuthFlowEntity> findFirstByIdAndWorkspaceIdAndUserId(Long id, Long workspaceId, Long userId);

    @Modifying
    @Query("delete from MetaOAuthFlowEntity flow where flow.expiresAt <= :now")
    void deleteExpired(@Param("now") LocalDateTime now);
}
