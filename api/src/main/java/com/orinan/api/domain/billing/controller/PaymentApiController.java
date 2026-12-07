package com.orinan.api.domain.billing.controller;

import com.orinan.api.common.api.Api;
import com.orinan.api.domain.billing.business.PaymentBusiness;
import com.orinan.api.domain.billing.controller.model.PaymentRequest;
import com.orinan.api.domain.billing.controller.model.PaymentResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workspaces/{workspaceId}/payments")
@RequiredArgsConstructor
public class PaymentApiController {

    private final PaymentBusiness paymentBusiness;

    @GetMapping
    public Api<List<PaymentResponse>> list(@AuthenticationPrincipal String email, @PathVariable Long workspaceId) {
        return Api.OK(paymentBusiness.list(email, workspaceId));
    }

    @PostMapping("/test")
    public Api<PaymentResponse> pay(@AuthenticationPrincipal String email, @PathVariable Long workspaceId,
                                    @Valid @RequestBody PaymentRequest request) {
        return Api.OK(paymentBusiness.testPay(email, workspaceId, request));
    }
}
