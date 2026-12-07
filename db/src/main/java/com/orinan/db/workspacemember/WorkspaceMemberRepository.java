package com.orinan.db.workspacemember;

import com.orinan.db.user.UserEntity;
import com.orinan.db.worksapce.WorkspaceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import com.orinan.db.workspacemember.enums.WorkspaceMemberRole;
import com.orinan.db.workspacemember.enums.WorkspaceMemberStatus;
import com.orinan.db.user.enums.UserStatus;
import com.orinan.db.worksapce.enums.WorkspaceStatus;
import org.springframework.data.jpa.repository.EntityGraph;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WorkspaceMemberRepository extends JpaRepository<WorkspaceMemberEntity, Long> {

    Optional<WorkspaceMemberEntity> findFirstByWorkspaceEntityAndUserEntity(WorkspaceEntity workspaceEntity, UserEntity userEntity);

    Optional<WorkspaceMemberEntity> findFirstByWorkspaceEntityAndUserEntityOrderByIdDesc(WorkspaceEntity workspace, UserEntity user);

    Optional<WorkspaceMemberEntity> findFirstByWorkspaceEntityAndUserEntityAndStatusOrderByIdDesc(
            WorkspaceEntity workspace, UserEntity user, WorkspaceMemberStatus status);

    List<WorkspaceMemberEntity> findByWorkspaceEntityAndUserEntityAndStatusOrderByIdDesc(
            WorkspaceEntity workspace, UserEntity user, WorkspaceMemberStatus status);

    @EntityGraph(attributePaths = "workspaceEntity")
    List<WorkspaceMemberEntity> findByUserEntityAndStatusAndWorkspaceEntityStatusOrderByWorkspaceEntityUpdatedAtDesc(
            UserEntity user, WorkspaceMemberStatus status, WorkspaceStatus workspaceStatus);

    @EntityGraph(attributePaths = "userEntity")
    List<WorkspaceMemberEntity> findByWorkspaceEntityAndStatusAndUserEntityStatusOrderById(
            WorkspaceEntity workspace, WorkspaceMemberStatus status, UserStatus userStatus);

    Optional<WorkspaceMemberEntity> findFirstByWorkspaceEntityAndRoleAndStatusOrderById(
            WorkspaceEntity workspace, WorkspaceMemberRole role, WorkspaceMemberStatus status);

    @EntityGraph(attributePaths = {"userEntity", "workspaceEntity"})
    @Query("select m from WorkspaceMemberEntity m where (:workspaceId is null or m.workspaceEntity.id = :workspaceId)")
    Page<WorkspaceMemberEntity> findForAdmin(@Param("workspaceId") Long workspaceId, Pageable pageable);

    long countByWorkspaceEntityIdAndStatusAndUserEntityStatus(Long workspaceId, WorkspaceMemberStatus status, UserStatus userStatus);

    long countByUserEntityAndRoleAndStatusAndWorkspaceEntityStatus(
            UserEntity user, WorkspaceMemberRole role, WorkspaceMemberStatus status, WorkspaceStatus workspaceStatus);
}
