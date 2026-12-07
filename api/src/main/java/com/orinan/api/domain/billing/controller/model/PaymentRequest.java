package com.orinan.api.domain.billing.controller.model;

import com.orinan.db.billing.PaymentEntity;
import jakarta.validation.constraints.NotNull;

public record PaymentRequest(@NotNull PaymentEntity.Method method) {
}
