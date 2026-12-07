package com.orinan.api.domain.billing.controller.model;

import com.orinan.db.billing.PaymentEntity;
import java.time.LocalDateTime;

public record PaymentResponse(Long id, Long workspaceId, int amount, PaymentEntity.Method method,
                              LocalDateTime at, LocalDateTime expiresAt, boolean test) {
}
