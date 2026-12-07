package com.orinan.api.domain.workspaceinvitation.business;

import com.orinan.api.domain.mail.business.MailBusiness;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.web.util.UriComponentsBuilder;

@Slf4j
@Component
@RequiredArgsConstructor
public class WorkspaceInvitationMailListener {

    private final MailBusiness mailBusiness;

    @Value("${frontend.base-url}")
    private String frontendBaseUrl;

    @TransactionalEventListener
    public void send(WorkspaceInvitationMailEvent event) {
        var inviteUrl = UriComponentsBuilder.fromUriString(frontendBaseUrl)
                .pathSegment("accept").queryParam("uuid", event.uuid()).toUriString();
        try {
            mailBusiness.sendLinkMail(event.workspaceName() + " 워크스페이스에 초대합니다",
                    "워크스페이스 초대를 수락하려면 아래 버튼을 눌러 주세요.",
                    event.email(), inviteUrl, "수락하기");
        } catch (RuntimeException exception) {
            log.warn("Workspace invitation mail could not be sent ({})", exception.getClass().getSimpleName());
        }
    }
}
