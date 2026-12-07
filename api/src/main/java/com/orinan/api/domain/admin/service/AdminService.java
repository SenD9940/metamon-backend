package com.orinan.api.domain.admin.service;

import com.orinan.db.user.UserEntity;
import com.orinan.db.user.UserRepository;
import com.orinan.db.user.enums.UserRole;
import com.orinan.db.user.enums.UserStatus;
import com.orinan.db.worksapce.WorkspaceEntity;
import com.orinan.db.worksapce.WorkspaceRepository;
import com.orinan.db.worksapce.enums.WorkspaceStatus;
import com.orinan.db.workspaceinvitaion.WorkspaceInvitationEntity;
import com.orinan.db.workspaceinvitaion.WorkspaceInvitationRepository;
import com.orinan.db.workspacemember.WorkspaceMemberEntity;
import com.orinan.db.workspacemember.WorkspaceMemberRepository;
import com.orinan.db.workspacemember.enums.WorkspaceMemberStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMemberRepository workspaceMemberRepository;
    private final WorkspaceInvitationRepository workspaceInvitationRepository;

    public Page<UserEntity> users(UserRole role, UserStatus status, String search, String emailHash, Pageable pageable) {
        return userRepository.search(role, status, search, emailHash, pageable);
    }

    public long countUsers() {
        return userRepository.count();
    }

    public long countRegisteredUsers() {
        return userRepository.countByStatus(UserStatus.REGISTERED);
    }

    public List<UserRepository.SignupDay> signups(LocalDateTime from, LocalDateTime until) {
        return userRepository.signupDays(from, until);
    }

    public Page<WorkspaceEntity> workspaces(Long workspaceId, String search, Pageable pageable) {
        return workspaceRepository.search(workspaceId, search, pageable);
    }

    public long countWorkspaces() {
        return workspaceRepository.countByStatus(WorkspaceStatus.REGISTERED);
    }

    public long countActiveWorkspaces(LocalDateTime now) {
        return workspaceRepository.countByStatusAndPassExpiresAtAfter(WorkspaceStatus.REGISTERED, now);
    }

    public long countPendingWorkspaces() {
        return workspaceRepository.countByStatusAndPassExpiresAtIsNull(WorkspaceStatus.REGISTERED);
    }

    public long countMembers(Long workspaceId) {
        return workspaceMemberRepository.countByWorkspaceEntityIdAndStatusAndUserEntityStatus(
                workspaceId, WorkspaceMemberStatus.JOINED, UserStatus.REGISTERED);
    }

    public Page<WorkspaceMemberEntity> members(Long workspaceId, Pageable pageable) {
        return workspaceMemberRepository.findForAdmin(workspaceId, pageable);
    }

    public Page<WorkspaceInvitationEntity> invitations(Long workspaceId, Pageable pageable) {
        return workspaceInvitationRepository.findForAdmin(workspaceId, pageable);
    }
}
