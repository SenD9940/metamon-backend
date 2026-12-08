package com.orinan.api.domain.platform.service;

import com.orinan.db.platform.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PlatformService {

    private static final Set<Platform> LOCAL_RECORD_PLATFORMS = Set.of(Platform.META);

    private final PlatformConnectionRepository connectionRepository;
    private final PlatformRecordRepository recordRepository;

    public List<PlatformConnectionEntity> connections(Long workspaceId) {
        return connections(workspaceId, Pageable.unpaged(Sort.by("id"))).getContent();
    }

    public Page<PlatformConnectionEntity> connections(Long workspaceId, Pageable pageable) {
        return connectionRepository.listSupported(workspaceId, Platform.SUPPORTED, pageable);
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

    public void revokeThreads(String accountId, LocalDateTime before) {
        connectionRepository.revokeThreads(accountId, before);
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
        return recordRepository.search(workspaceId, platform, LOCAL_RECORD_PLATFORMS, kind, search, pageable);
    }

    public long countConnections() {
        return connectionRepository.countConnections(Platform.SUPPORTED);
    }

    public long countPlatforms() {
        return connectionRepository.countPlatforms(Platform.SUPPORTED);
    }

    public List<PlatformRecordRepository.Totals> totals(Long workspaceId, Platform platform) {
        return recordRepository.totals(workspaceId, platform, LOCAL_RECORD_PLATFORMS);
    }
}
