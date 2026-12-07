package com.orinan.api.domain.platform.service;

import com.orinan.db.platform.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PlatformService {

    private final PlatformConnectionRepository connectionRepository;
    private final PlatformRecordRepository recordRepository;

    public List<PlatformConnectionEntity> connections(Long workspaceId) {
        return connectionRepository.findByWorkspaceIdOrderById(workspaceId);
    }

    public Page<PlatformConnectionEntity> connections(Long workspaceId, Pageable pageable) {
        return workspaceId == null ? connectionRepository.findAll(pageable)
                : connectionRepository.findByWorkspaceId(workspaceId, pageable);
    }

    public Optional<PlatformConnectionEntity> connection(Long workspaceId, Platform platform) {
        return connectionRepository.findByWorkspaceIdAndPlatform(workspaceId, platform);
    }

    public PlatformConnectionEntity save(PlatformConnectionEntity entity) {
        return connectionRepository.save(entity);
    }

    public void delete(PlatformConnectionEntity entity) {
        connectionRepository.delete(entity);
    }

    public boolean hasRecords(Long workspaceId, Platform platform) {
        return recordRepository.existsByWorkspaceIdAndPlatform(workspaceId, platform);
    }

    public void saveRecords(List<PlatformRecordEntity> entities) {
        recordRepository.saveAll(entities);
    }

    public PlatformRecordEntity save(PlatformRecordEntity entity) {
        return recordRepository.save(entity);
    }

    public Optional<PlatformRecordEntity> findMetaDraft(Long id, Long workspaceId) {
        return recordRepository.findByIdAndWorkspaceIdAndPlatformAndKindAndStatus(
                id, workspaceId, Platform.META, PlatformRecordEntity.Kind.AD, "초안");
    }

    public boolean hasMetaParent(Long id, Long workspaceId, PlatformRecordEntity.Kind kind) {
        return recordRepository.findByIdAndWorkspaceIdAndPlatformAndKind(id, workspaceId, Platform.META, kind).isPresent();
    }

    public Page<PlatformRecordEntity> records(Long workspaceId, Platform platform, PlatformRecordEntity.Kind kind,
                                              String search, Pageable pageable) {
        return recordRepository.search(workspaceId, platform, kind, search, pageable);
    }

    public long countConnections() {
        return connectionRepository.count();
    }

    public long countPlatforms() {
        return connectionRepository.countPlatforms();
    }

    public List<PlatformRecordRepository.Totals> totals(Long workspaceId, Platform platform) {
        return recordRepository.totals(workspaceId, platform);
    }
}
