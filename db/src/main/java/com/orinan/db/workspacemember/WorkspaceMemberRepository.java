package com.orinan.db.workspacemember;

import com.orinan.db.user.UserEntity;
import com.orinan.db.worksapce.WorkspaceEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WorkspaceMemberRepository extends JpaRepository<WorkspaceMemberEntity, Long> {

    Optional<WorkspaceMemberEntity> findFirstByWorkspaceEntityAndUserEntity(WorkspaceEntity workspaceEntity, UserEntity userEntity);
}
