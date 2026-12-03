package com.orinan.api.domain.workspace;

import com.orinan.api.domain.user.service.UserService;
import com.orinan.api.domain.workspace.business.WorkspaceBusiness;
import com.orinan.api.domain.workspace.controller.model.WorkspaceRegisterRequest;
import com.orinan.api.domain.workspace.service.WorkspaceService;
import com.orinan.api.domain.workspacemember.business.WorkspaceMemberBusiness;
import com.orinan.api.domain.workspacemember.service.WorkspaceMemberService;
import com.orinan.db.crypto.SearchHashEncoder;
import com.orinan.db.worksapce.enums.WorkspaceStatus;
import com.orinan.db.workspacemember.WorkspaceMemberRepository;
import com.orinan.db.workspacemember.enums.WorkspaceMemberRole;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class WorkspaceCreateTest {
    WorkspaceBusiness workspaceBusiness;
    WorkspaceMemberRepository workspaceMemberRepository;
    WorkspaceService workspaceService;
    UserService userService;
    SearchHashEncoder searchHashEncoder;

    @Autowired
    public WorkspaceCreateTest(
            WorkspaceBusiness workspaceBusiness,
            WorkspaceMemberRepository workspaceMemberRepository,
            UserService userService,
            WorkspaceService workspaceService,
            SearchHashEncoder searchHashEncoder

    ){
        this.workspaceBusiness = workspaceBusiness;
        this.workspaceMemberRepository = workspaceMemberRepository;
        this.userService = userService;
        this.workspaceService = workspaceService;
        this.searchHashEncoder = searchHashEncoder;
    }

    @Test
    @Transactional
    void test(){
        WorkspaceRegisterRequest request = new WorkspaceRegisterRequest("테스트 워크스페이스");
        var response = workspaceBusiness.register(request, "dnqlsdnqls529@naver.com");
        var hash = searchHashEncoder.encode("dnqlsdnqls529@naver.com");
        var userEntity = userService.findByEmailSearchHashWithThrow(hash);
        var workspaceEntity = workspaceService.findByIdAndStatusWithThrow(response.getId(), WorkspaceStatus.REGISTERED);
        var workspaceMemberEntity = workspaceMemberRepository.findFirstByWorkspaceEntityAndUserEntity(workspaceEntity, userEntity).orElse(null);
        Assertions.assertThat(workspaceMemberEntity.getRole()).isEqualTo(WorkspaceMemberRole.MASTER);
    }
}
