package com.orinan.api.domain.metaad.error;

import com.orinan.api.common.code.CodeIfs;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MetaAdPublishingErrorCode implements CodeIfs {

    DRAFT_NOT_FOUND(404, 6904, "게시할 광고 초안을 찾을 수 없습니다."),
    AD_NOT_FOUND(404, 6910, "연결한 광고 계정에서 해당 광고를 찾을 수 없습니다."),
    AD_EDIT_UNSUPPORTED(400, 6911, "이 형식의 광고에서는 선택한 설정을 변경할 수 없습니다."),
    AD_EDIT_BUSY(409, 6912, "광고 자동 작업이 진행 중입니다. 잠시 후 다시 시도해 주세요."),
    AD_EDIT_STALE(409, 6913, "광고 소재가 바뀌었습니다. 다시 불러온 뒤 수정해 주세요."),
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
