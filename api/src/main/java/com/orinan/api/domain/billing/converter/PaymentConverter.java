package com.orinan.api.domain.billing.converter;

import com.orinan.api.common.annotation.Converter;
import com.orinan.api.domain.billing.controller.model.PaymentResponse;
import com.orinan.db.billing.PaymentEntity;

@Converter
public class PaymentConverter {

    public PaymentResponse toResponse(PaymentEntity entity) {
        return new PaymentResponse(entity.getId(), entity.getWorkspaceId(), entity.getAmount(), entity.getMethod(),
                entity.getAt(), entity.getExpiresAt(), true);
    }
}
