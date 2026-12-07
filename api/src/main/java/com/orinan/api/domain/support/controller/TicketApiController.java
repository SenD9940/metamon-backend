package com.orinan.api.domain.support.controller;

import com.orinan.api.common.api.Api;
import com.orinan.api.domain.support.business.TicketBusiness;
import com.orinan.api.domain.support.controller.model.TicketRequest;
import com.orinan.api.domain.support.controller.model.TicketResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workspaces/{workspaceId}/tickets")
@RequiredArgsConstructor
public class TicketApiController {

    private final TicketBusiness ticketBusiness;

    @GetMapping
    public Api<List<TicketResponse>> list(@AuthenticationPrincipal String email, @PathVariable Long workspaceId) {
        return Api.OK(ticketBusiness.list(email, workspaceId));
    }

    @PostMapping
    public Api<TicketResponse> register(@AuthenticationPrincipal String email, @PathVariable Long workspaceId,
                                        @Valid @RequestBody TicketRequest request) {
        return Api.OK(ticketBusiness.register(email, workspaceId, request));
    }
}
