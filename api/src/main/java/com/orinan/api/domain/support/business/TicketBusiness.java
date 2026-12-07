package com.orinan.api.domain.support.business;

import com.orinan.api.common.annotation.Business;
import com.orinan.api.domain.activity.business.ActivityBusiness;
import com.orinan.api.domain.support.controller.model.TicketRequest;
import com.orinan.api.domain.support.controller.model.TicketResponse;
import com.orinan.api.domain.support.converter.TicketConverter;
import com.orinan.api.domain.support.service.TicketService;
import com.orinan.api.domain.workspace.business.WorkspaceAccess;
import com.orinan.db.activity.ActivityEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Business
@RequiredArgsConstructor
public class TicketBusiness {

    private final WorkspaceAccess workspaceAccess;
    private final TicketService ticketService;
    private final TicketConverter ticketConverter;
    private final ActivityBusiness activityBusiness;

    @Transactional(readOnly = true)
    public List<TicketResponse> list(String email, Long workspaceId) {
        workspaceAccess.requireMember(email, workspaceId);
        return ticketService.list(workspaceId).stream().map(ticketConverter::toResponse).toList();
    }

    @Transactional
    public TicketResponse register(String email, Long workspaceId, TicketRequest request) {
        workspaceAccess.lockMember(email, workspaceId);
        var ticket = ticketService.save(ticketConverter.toEntity(workspaceId, request));
        activityBusiness.record(workspaceId, ActivityEntity.Kind.SUPPORT, "지원 문의 접수", ticket.getTitle());
        return ticketConverter.toResponse(ticket);
    }
}
