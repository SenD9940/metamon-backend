package com.orinan.api.domain.support.service;

import com.orinan.db.support.TicketEntity;
import com.orinan.db.support.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository repository;

    public TicketEntity save(TicketEntity entity) {
        return repository.save(entity);
    }

    public List<TicketEntity> list(Long workspaceId) {
        return repository.findByWorkspaceIdOrderByIdDesc(workspaceId);
    }

    public Page<TicketEntity> page(Long workspaceId, Pageable pageable) {
        return workspaceId == null ? repository.findAll(pageable) : repository.findByWorkspaceId(workspaceId, pageable);
    }
    public Optional<TicketEntity> lock(Long id) {
        return repository.findFirstById(id);
    }

    public long count() {
        return repository.count();
    }

    public long countReceived() {
        return repository.countByStatus(TicketEntity.Status.RECEIVED);
    }
}
