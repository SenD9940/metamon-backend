package com.orinan.db.workspaceinvitaion;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WorkspaceInvitationRepository extends JpaRepository<WorkspaceInvitationEntity, Long> {

    Optional<WorkspaceInvitationEntity> findFirstByUuidHash(String uuidHash);
}
