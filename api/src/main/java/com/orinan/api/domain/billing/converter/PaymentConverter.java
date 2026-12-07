package com.orinan.api.domain.billing.converter;

import com.orinan.api.common.annotation.Converter;
import com.orinan.api.domain.billing.controller.model.PaymentResponse;
import com.orinan.db.billing.PaymentEntity;

import java.time.LocalDateTime;

@Converter
public class PaymentConverter {

    public PaymentEntity toEntity(Long workspaceId, int amount, PaymentEntity.Method method, LocalDateTime now) {
        return PaymentEntity.builder().workspaceId(workspaceId).amount(amount).method(method)
                .at(now).expiresAt(now.plusMonths(1)).build();
    }

    public PaymentResponse toResponse(PaymentEntity entity) {
        return new PaymentResponse(entity.getId(), entity.getWorkspaceId(), entity.getAmount(), entity.getMethod(),
                entity.getAt(), entity.getExpiresAt(), true);
    }
}
