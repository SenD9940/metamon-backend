package com.orinan.api.domain.billing.business;

import com.orinan.api.common.annotation.Business;
import com.orinan.api.common.code.ApiCode;
import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.activity.business.ActivityBusiness;
import com.orinan.api.domain.billing.controller.model.PaymentRequest;
import com.orinan.api.domain.billing.controller.model.PaymentResponse;
import com.orinan.api.domain.billing.converter.PaymentConverter;
import com.orinan.api.domain.billing.service.PaymentService;
import com.orinan.api.domain.workspace.business.WorkspaceAccess;
import com.orinan.db.activity.ActivityEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Business
@RequiredArgsConstructor
public class PaymentBusiness {

    public static final int PASS_PRICE = 49_500;

    private final WorkspaceAccess workspaceAccess;
    private final PaymentService paymentService;
    private final PaymentConverter paymentConverter;
    private final ActivityBusiness activityBusiness;

    @Value("${metamon.billing.test-enabled:false}")
    private boolean testEnabled;

    @Transactional(readOnly = true)
    public List<PaymentResponse> list(String email, Long workspaceId) {
        workspaceAccess.requireMember(email, workspaceId);
        return paymentService.list(workspaceId).stream().map(paymentConverter::toResponse).toList();
    }

    @Transactional
    public PaymentResponse testPay(String email, Long workspaceId, PaymentRequest request) {
        if (!testEnabled) {
            throw new ApiException(ApiCode.FORBIDDEN, "테스트 결제가 비활성화되어 있습니다.");
        }
        var workspace = workspaceAccess.lockOwner(email, workspaceId).getWorkspaceEntity();
        var now = LocalDateTime.now();
        if (workspace.getPassExpiresAt() != null && workspace.getPassExpiresAt().isAfter(now)) {
            throw new ApiException(ApiCode.CONFLICT, "이미 이용 중인 이용권이 있습니다.");
        }
        var payment = paymentService.save(paymentConverter.toEntity(workspaceId, PASS_PRICE, request.method(), now));
        workspace.setPassExpiresAt(payment.getExpiresAt());
        workspace.setUpdatedAt(now);
        activityBusiness.record(workspaceId, ActivityEntity.Kind.BILLING, "이용권 테스트 결제 완료", workspace.getName());
        return paymentConverter.toResponse(payment);
    }
}
