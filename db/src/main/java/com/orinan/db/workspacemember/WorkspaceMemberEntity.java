package com.orinan.db.workspacemember;

import com.orinan.db.BaseEntity;
import com.orinan.db.user.UserEntity;
import com.orinan.db.worksapce.WorkspaceEntity;
import com.orinan.db.workspacemember.enums.WorkspaceMemberRole;
import com.orinan.db.workspacemember.enums.WorkspaceMemberStatus;
import jakarta.persistence.*;
import lombok.*;

import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "workspace_members")
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class WorkspaceMemberEntity extends BaseEntity {

    @JoinColumn(name = "workspace_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private WorkspaceEntity workspaceEntity;

    @JoinColumn(name = "user_id", nullable = false)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private UserEntity userEntity;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private WorkspaceMemberRole role;

    @Enumerated(EnumType.STRING)
    @Column(length = 30, nullable = false)
    private WorkspaceMemberStatus status;

    private LocalDateTime joinedAt;
}
