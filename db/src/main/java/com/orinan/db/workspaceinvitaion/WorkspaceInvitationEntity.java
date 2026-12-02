package com.orinan.db.workspaceinvitaion;

import com.orinan.db.BaseEntity;
import com.orinan.db.user.UserEntity;
import com.orinan.db.worksapce.WorkspaceEntity;
import com.orinan.db.workspaceinvitaion.enums.WorkspaceInvitationStatus;
import com.orinan.db.workspacemember.enums.WorkspaceMemberRole;
import jakarta.persistence.*;
import lombok.experimental.SuperBuilder;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "workspace_invitations")
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class WorkspaceInvitationEntity extends BaseEntity {

    @JoinColumn(name = "workspace_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private WorkspaceEntity workspaceEntity;

    @JoinColumn(name = "user_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private UserEntity userEntity;

    @Column(length = 64, nullable = false)
    private String uuidHash;

    @Enumerated(EnumType.STRING)
    @Column(length = 30, nullable = false)
    private WorkspaceInvitationStatus status;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private WorkspaceMemberRole role;

    private LocalDateTime acceptedAt;

    private LocalDateTime expiresAt;

    private LocalDateTime createdAt;

}
