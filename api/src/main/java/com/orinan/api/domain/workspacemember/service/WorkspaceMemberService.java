package com.orinan.api.domain.workspacemember.service;

import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.workspacemember.error.WorkspaceMemberErrorCode;
import com.orinan.db.user.UserEntity;
import com.orinan.db.worksapce.WorkspaceEntity;
import com.orinan.db.workspacemember.WorkspaceMemberEntity;
import com.orinan.db.workspacemember.WorkspaceMemberRepository;
import com.orinan.db.user.enums.UserStatus;
import com.orinan.db.worksapce.enums.WorkspaceStatus;
import com.orinan.db.workspacemember.enums.WorkspaceMemberRole;
import com.orinan.db.workspacemember.enums.WorkspaceMemberStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class WorkspaceMemberService {

    private final WorkspaceMemberRepository workspaceMemberRepository;

    public WorkspaceMemberEntity save(WorkspaceMemberEntity entity){
        return workspaceMemberRepository.save(entity);
    }

    public Optional<WorkspaceMemberEntity> findJoined(WorkspaceEntity workspace, UserEntity user) {
        return workspaceMemberRepository.findFirstByWorkspaceEntityAndUserEntityAndStatusOrderByIdDesc(
                workspace, user, WorkspaceMemberStatus.JOINED);
    }

    public List<WorkspaceMemberEntity> joinedMemberships(WorkspaceEntity workspace, UserEntity user) {
        return workspaceMemberRepository.findByWorkspaceEntityAndUserEntityAndStatusOrderByIdDesc(
                workspace, user, WorkspaceMemberStatus.JOINED);
    }

    public Optional<WorkspaceMemberEntity> findLatest(WorkspaceEntity workspace, UserEntity user) {
        return workspaceMemberRepository.findFirstByWorkspaceEntityAndUserEntityOrderByIdDesc(workspace, user);
    }

    public List<WorkspaceMemberEntity> listWorkspaces(UserEntity user) {
        return workspaceMemberRepository.findByUserEntityAndStatusAndWorkspaceEntityStatusOrderByWorkspaceEntityUpdatedAtDesc(
                user, WorkspaceMemberStatus.JOINED, WorkspaceStatus.REGISTERED);
    }

    public List<WorkspaceMemberEntity> listMembers(WorkspaceEntity workspace) {
        return workspaceMemberRepository.findByWorkspaceEntityAndStatusAndUserEntityStatusOrderById(
                workspace, WorkspaceMemberStatus.JOINED, UserStatus.REGISTERED);
    }

    public Optional<WorkspaceMemberEntity> findOwner(WorkspaceEntity workspace) {
        return workspaceMemberRepository.findFirstByWorkspaceEntityAndRoleAndStatusOrderById(
                workspace, WorkspaceMemberRole.MASTER, WorkspaceMemberStatus.JOINED);
    }

    public long countOwned(UserEntity user) {
        return workspaceMemberRepository.countByUserEntityAndRoleAndStatusAndWorkspaceEntityStatus(
                user, WorkspaceMemberRole.MASTER, WorkspaceMemberStatus.JOINED, WorkspaceStatus.REGISTERED);
    }

    public WorkspaceMemberEntity findFirstByWorkspaceEntityAndUserEntity(WorkspaceEntity workspaceEntity, UserEntity userEntity){
        return workspaceMemberRepository.findFirstByWorkspaceEntityAndUserEntity(workspaceEntity, userEntity).orElseThrow(() -> new ApiException(WorkspaceMemberErrorCode.MEMBER_NOT_FOUND));
    }

}
