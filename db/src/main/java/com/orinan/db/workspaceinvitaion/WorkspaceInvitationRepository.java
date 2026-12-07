package com.orinan.db.workspaceinvitaion;

import com.orinan.db.workspaceinvitaion.enums.WorkspaceInvitationStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

public interface WorkspaceInvitationRepository extends JpaRepository<WorkspaceInvitationEntity, Long> {

    @EntityGraph(attributePaths = {"workspaceEntity", "userEntity"})
    @Query("select i from WorkspaceInvitationEntity i where (:workspaceId is null or i.workspaceEntity.id = :workspaceId)")
    Page<WorkspaceInvitationEntity> findForAdmin(@Param("workspaceId") Long workspaceId, Pageable pageable);

    Optional<WorkspaceInvitationEntity> findFirstByUuidHash(String uuidHash);

    @Query("select i.workspaceEntity.id from WorkspaceInvitationEntity i where i.id = :id")
    Optional<Long> findWorkspaceId(@Param("id") Long id);

    @Query("select i.workspaceEntity.id from WorkspaceInvitationEntity i where i.uuidHash = :hash")
    Optional<Long> findWorkspaceIdByUuidHash(@Param("hash") String hash);

    @EntityGraph(attributePaths = {"workspaceEntity", "userEntity"})
    List<WorkspaceInvitationEntity> findByWorkspaceEntityIdAndStatusAndExpiresAtAfterOrderByIdDesc(
            Long workspaceId, WorkspaceInvitationStatus status, LocalDateTime now);

    @EntityGraph(attributePaths = {"workspaceEntity", "userEntity"})
    @Query("""
            select i from WorkspaceInvitationEntity i
            where i.userEntity.id = :userId
              and i.status = com.orinan.db.workspaceinvitaion.enums.WorkspaceInvitationStatus.PENDING
              and i.workspaceEntity.status = com.orinan.db.worksapce.enums.WorkspaceStatus.REGISTERED
              and i.expiresAt > :now order by i.id desc
            """)
    List<WorkspaceInvitationEntity> findReceived(@Param("userId") Long userId, @Param("now") LocalDateTime now);

    @Query("""
            select count(i) from WorkspaceInvitationEntity i left join i.userEntity u
            where i.workspaceEntity.id = :workspaceId and (u.id = :userId or i.targetEmailHash = :emailHash)
              and i.status = com.orinan.db.workspaceinvitaion.enums.WorkspaceInvitationStatus.PENDING
              and i.expiresAt > :now
            """)
    long countPending(@Param("workspaceId") Long workspaceId, @Param("userId") Long userId,
                      @Param("emailHash") String emailHash, @Param("now") LocalDateTime now);
}
