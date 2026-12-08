package com.orinan.api.domain.billing.service;

import com.orinan.db.billing.PaymentEntity;
import com.orinan.db.billing.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository repository;

    public Page<PaymentEntity> page(Long workspaceId, Pageable pageable) {
        return workspaceId == null ? repository.findAll(pageable) : repository.findByWorkspaceId(workspaceId, pageable);
    }

}
