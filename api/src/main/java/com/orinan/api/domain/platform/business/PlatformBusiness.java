package com.orinan.api.domain.platform.business;

import com.orinan.api.common.annotation.Business;
import com.orinan.api.common.api.PageResponse;
import com.orinan.api.common.code.ApiCode;
import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.activity.business.ActivityBusiness;
import com.orinan.api.domain.naver.error.NaverConnectionErrorCode;
import com.orinan.api.domain.threads.error.ThreadsConnectionErrorCode;
import com.orinan.api.domain.platform.controller.model.PlatformRequests;
import com.orinan.api.domain.platform.controller.model.PlatformResponses;
import com.orinan.api.domain.platform.converter.PlatformConverter;
import com.orinan.api.domain.platform.service.PlatformService;
import com.orinan.api.domain.workspace.business.WorkspaceAccess;
import com.orinan.api.domain.studio.service.DraftService;
import com.orinan.api.domain.workspace.error.WorkspaceErrorCode;
import com.orinan.db.workspacemember.enums.WorkspaceMemberRole;
import com.orinan.db.activity.ActivityEntity;
import com.orinan.db.platform.Platform;
import com.orinan.db.platform.PlatformConnectionEntity;
import com.orinan.db.platform.PlatformRecordEntity;
import com.orinan.db.platform.PlatformRecordEntity.Kind;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.URISyntaxException;
import java.time.LocalDateTime;
import java.util.List;

@Business
@RequiredArgsConstructor
public class PlatformBusiness {

    private final WorkspaceAccess workspaceAccess;
    private final PlatformService platformService;
    private final DraftService draftService;
    private final PlatformConverter platformConverter;
    private final ActivityBusiness activityBusiness;

    @Transactional(readOnly = true)
    public List<PlatformResponses.Connection> connections(String email, Long workspaceId) {
        workspaceAccess.requireMember(email, workspaceId);
        return platformService.connections(workspaceId).stream().map(platformConverter::toResponse).toList();
    }

    @Transactional
    public PlatformResponses.Connection connect(String email, Long workspaceId, Platform platform, PlatformRequests.Connection request) {
        requireLocalPlatform(platform);
        var workspace = workspaceAccess.lockMember(email, workspaceId).getWorkspaceEntity();
        if (platformService.connection(workspaceId, platform).isPresent()) {
            throw new ApiException(ApiCode.CONFLICT, "이미 연결된 플랫폼입니다.");
        }
        var now = LocalDateTime.now();
        var connection = platformService.save(platformConverter.toConnection(workspaceId, platform, request.account(), now));
        if (!platformService.hasRecords(workspaceId, platform)) {
            platformService.saveRecords(PlatformSamples.records(workspaceId, platform, now));
        }
        workspace.setUpdatedAt(now);
        activityBusiness.record(workspaceId, ActivityEntity.Kind.CONNECTION, "목업 플랫폼 연결", platform.name());
        return platformConverter.toResponse(connection);
    }

    @Transactional
    public void disconnect(String email, Long workspaceId, Platform platform) {
        requireLocalPlatform(platform);
        var member = workspaceAccess.lockMember(email, workspaceId);
        var workspace = member.getWorkspaceEntity();
        var connection = requireConnection(workspaceId, platform);
        if (connection.getExternalAccountId() != null && member.getRole() != WorkspaceMemberRole.MASTER) {
            throw new ApiException(WorkspaceErrorCode.ACCESS_DENIED);
        }
        platformService.delete(connection);
        workspace.setUpdatedAt(LocalDateTime.now());
        activityBusiness.record(workspaceId, ActivityEntity.Kind.CONNECTION, "플랫폼 연결 해제", platform.name());
    }

    @Transactional(readOnly = true)
    public PageResponse<PlatformResponses.Record> records(String email, Long workspaceId, Platform platform, Kind kind,
                                                           String search, Pageable pageable) {
        requireLocalPlatform(platform);
        workspaceAccess.requireMember(email, workspaceId);
        requireConnection(workspaceId, platform);
        return PageResponse.from(platformService.records(workspaceId, platform, kind, search, pageable)
                .map(platformConverter::toResponse));
    }

    @Transactional(readOnly = true)
    public List<PlatformResponses.Totals> totals(String email, Long workspaceId, Platform platform) {
        workspaceAccess.requireMember(email, workspaceId);
        if (platform != null) requireLocalPlatform(platform);
        return platformService.totals(workspaceId, platform).stream().map(platformConverter::toResponse).toList();
    }

    @Transactional
    public PlatformResponses.Record campaign(String email, Long workspaceId, PlatformRequests.Campaign request) {
        requireMetaAccess(email, workspaceId);
        return save(platformConverter.toDraft(workspaceId, request), "Meta 캠페인 초안 저장");
    }

    @Transactional
    public PlatformResponses.Record adSet(String email, Long workspaceId, PlatformRequests.AdSet request) {
        requireMetaAccess(email, workspaceId);
        requireParent(request.campaignId(), workspaceId, Kind.CAMPAIGN);
        if (request.startDate() != null && request.endDate() != null && request.endDate().isBefore(request.startDate())) {
            throw new ApiException(ApiCode.BAD_REQUEST, "종료일은 시작일 이후여야 합니다.");
        }
        return save(platformConverter.toDraft(workspaceId, request), "Meta 광고 세트 초안 저장");
    }

    @Transactional
    public PlatformResponses.Record ad(String email, Long workspaceId, PlatformRequests.Ad request) {
        var connection = requireMetaAccess(email, workspaceId);
        if (request.adSetId() != null) {
            requireParent(request.adSetId(), workspaceId, Kind.AD_SET);
        } else if (connection.getExternalAccountId() == null) {
            throw new ApiException(ApiCode.BAD_REQUEST, "연결할 광고 세트를 선택해 주세요.");
        } else if (request.destinationUrl() == null || request.destinationUrl().isBlank()) {
            throw new ApiException(ApiCode.BAD_REQUEST, "광고 랜딩 페이지 주소를 입력해 주세요.");
        }
        if (request.creativeDraftId() != null && draftService.findInWorkspace(request.creativeDraftId(), workspaceId).isEmpty()) {
            throw new ApiException(ApiCode.BAD_REQUEST, "현재 워크스페이스에서 저장한 소재를 선택해 주세요.");
        }
        if (request.destinationUrl() != null && !request.destinationUrl().isBlank()) {
            validateDestinationUrl(request.destinationUrl().trim());
        }
        return save(platformConverter.toDraft(workspaceId, request), "Meta 광고 초안 저장");
    }

    private void requireLocalPlatform(Platform platform) {
        if (platform == Platform.NAVER) throw new ApiException(NaverConnectionErrorCode.USE_NAVER_COMMERCE);
        if (platform == Platform.THREADS) throw new ApiException(ThreadsConnectionErrorCode.USE_THREADS);
        if (!Platform.SUPPORTED.contains(platform)) {
            throw new ApiException(ApiCode.NOT_FOUND, "지원하는 플랫폼을 찾을 수 없습니다.");
        }
    }

    private PlatformConnectionEntity requireMetaAccess(String email, Long workspaceId) {
        workspaceAccess.lockMember(email, workspaceId);
        return requireConnection(workspaceId, Platform.META);
    }

    private PlatformConnectionEntity requireConnection(Long workspaceId, Platform platform) {
        return platformService.connection(workspaceId, platform)
                .orElseThrow(() -> new ApiException(ApiCode.NOT_FOUND, "플랫폼 연결을 찾을 수 없습니다."));
    }

    private void requireParent(Long id, Long workspaceId, Kind kind) {
        if (!platformService.hasMetaParent(id, workspaceId, kind)) {
            throw new ApiException(ApiCode.BAD_REQUEST, "현재 워크스페이스의 상위 광고 항목을 선택해 주세요.");
        }
    }

    private void validateDestinationUrl(String url) {
        try {
            var uri = new URI(url);
            if (uri.getHost() != null && uri.getUserInfo() == null
                    && ("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme()))) {
                return;
            }
        } catch (URISyntaxException ignored) {
            // 입력 형식 오류는 공통 API 응답으로 반환합니다.
        }
        throw new ApiException(ApiCode.BAD_REQUEST, "유효한 HTTP 또는 HTTPS 주소를 입력해 주세요.");
    }

    private PlatformResponses.Record save(PlatformRecordEntity entity, String activityTitle) {
        var record = platformService.save(entity);
        activityBusiness.record(record.getWorkspaceId(), ActivityEntity.Kind.CONTENT, activityTitle, record.getName());
        return platformConverter.toResponse(record);
    }
}
