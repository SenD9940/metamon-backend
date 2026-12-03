package com.orinan.api.domain.workspacemember.service;

import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.workspacemember.error.WorkspaceMemberErrorCode;
import com.orinan.db.user.UserEntity;
import com.orinan.db.worksapce.WorkspaceEntity;
import com.orinan.db.workspacemember.WorkspaceMemberEntity;
import com.orinan.db.workspacemember.WorkspaceMemberRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WorkspaceMemberService {

    private final WorkspaceMemberRepository workspaceMemberRepository;

    public WorkspaceMemberEntity save(WorkspaceMemberEntity entity){
        return workspaceMemberRepository.save(entity);
    }

    public WorkspaceMemberEntity findFirstByWorkspaceEntityAndUserEntity(WorkspaceEntity workspaceEntity, UserEntity userEntity){
        return workspaceMemberRepository.findFirstByWorkspaceEntityAndUserEntity(workspaceEntity, userEntity).orElseThrow(() -> new ApiException(WorkspaceMemberErrorCode.MEMBER_NOT_FOUND));
    }

}
