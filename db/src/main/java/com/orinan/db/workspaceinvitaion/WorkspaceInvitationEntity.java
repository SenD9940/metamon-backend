package com.orinan.db.workspaceinvitaion;

import com.orinan.db.BaseEntity;
import com.orinan.db.user.UserEntity;
import com.orinan.db.worksapce.WorkspaceEntity;
import com.orinan.db.workspaceinvitaion.enums.WorkspaceInvitationRole;
import com.orinan.db.workspaceinvitaion.enums.WorkspaceInvitationStatus;
import jakarta.persistence.*;
import lombok.experimental.SuperBuilder;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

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

    @Column(length = 100, nullable = false)
    private String uuid;

    @Enumerated(EnumType.STRING)
    @Column(length = 30, nullable = false)
    private WorkspaceInvitationStatus status;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private WorkspaceInvitationRole role;

    private LocalDateTime acceptedAt;

    private LocalDateTime expiresAt;

    private LocalDateTime createdAt;

}
