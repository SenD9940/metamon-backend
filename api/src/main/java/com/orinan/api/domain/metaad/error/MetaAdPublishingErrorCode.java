package com.orinan.api.domain.metaad.error;

import com.orinan.api.common.code.CodeIfs;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MetaAdPublishingErrorCode implements CodeIfs {

    DRAFT_NOT_FOUND(404, 6904, "게시할 광고 초안을 찾을 수 없습니다."),
    DESTINATION_REQUIRED(400, 6901, "광고 초안에 유효한 랜딩 페이지 링크가 필요합니다."),
    BUDGET_INVALID(400, 6902, "광고 계정 통화에 맞는 일 예산을 입력해 주세요."),
    PAGE_UNAVAILABLE(403, 6903, "게시할 수 있는 Facebook 페이지를 선택해 주세요."),
    REAUTHORIZE(409, 6906, "광고 관리 및 페이지 권한을 포함해 Meta 계정을 다시 연결해 주세요."),
    AD_PLAN_INVALID(422, 6907, "이 광고의 자동 설정을 만들 수 없습니다."),
    PUBLISH_INTERRUPTED(503, 6908, "광고 게시가 중단되었습니다. 진행 상태를 확인해 주세요.");

    private final Integer httpStatusCode;
    private final Integer code;
    private final String description;
}
