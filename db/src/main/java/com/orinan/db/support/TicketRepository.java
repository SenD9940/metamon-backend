package com.orinan.db.support;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import java.util.List;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<TicketEntity, Long> {
    List<TicketEntity> findByWorkspaceIdOrderByIdDesc(Long workspaceId);
    Page<TicketEntity> findByWorkspaceId(Long workspaceId, Pageable pageable);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<TicketEntity> findFirstById(Long id);

    long countByStatus(TicketEntity.Status status);
}
