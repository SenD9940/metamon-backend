package com.orinan.db.metaad;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface MetaAdDeploymentRepository extends JpaRepository<MetaAdDeploymentEntity, Long> {

    List<MetaAdDeploymentEntity> findByWorkspaceIdOrderByIdDesc(Long workspaceId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<MetaAdDeploymentEntity> findByWorkspaceIdAndLocalAdId(Long workspaceId, Long localAdId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<MetaAdDeploymentEntity> findFirstById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select ad from MetaAdDeploymentEntity ad where ad.workspaceId = :workspaceId and ad.accountId = :accountId
            and (ad.activeAdId = :adId or ad.candidateAdId = :adId)
            """)
    Optional<MetaAdDeploymentEntity> findByMetaAd(Long workspaceId, String accountId, String adId);

    @Query("select ad.id from MetaAdDeploymentEntity ad where ad.state in :states")
    List<Long> findIdsByStateIn(@Param("states") Collection<MetaAdDeploymentEntity.State> states);
}
