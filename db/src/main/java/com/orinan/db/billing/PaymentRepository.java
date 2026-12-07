package com.orinan.db.billing;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PaymentRepository extends JpaRepository<PaymentEntity, Long> {
    List<PaymentEntity> findByWorkspaceIdOrderByIdDesc(Long workspaceId);
    Page<PaymentEntity> findByWorkspaceId(Long workspaceId, Pageable pageable);

}
