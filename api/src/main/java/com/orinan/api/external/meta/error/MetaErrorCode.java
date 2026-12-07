package com.orinan.api.external.meta.error;

import com.orinan.api.common.code.CodeIfs;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum MetaErrorCode implements CodeIfs {

    NOT_CONFIGURED(503, 6801, "서버에 Meta 앱 설정이 필요합니다."),
    OAUTH_SESSION_INVALID(400, 6802, "Meta 연결 요청이 만료되었거나 이미 사용되었습니다. 다시 연결해 주세요."),
    AUTHORIZATION_FAILED(400, 6803, "Meta 인증을 완료할 수 없습니다. 다시 연결해 주세요."),
    NO_ACCOUNTS(422, 6804, "이 Meta 계정으로 조회할 수 있는 광고 계정이 없습니다."),
    NOT_CONNECTED(404, 6805, "실제 Meta 광고 계정을 연결해 주세요."),
    RECONNECT_REQUIRED(409, 6806, "Meta 인증이 만료되었거나 취소되었습니다. 다시 연결해 주세요."),
    PERMISSION_REQUIRED(403, 6807, "Meta 광고 계정 조회 권한을 확인해 주세요."),
    RATE_LIMITED(429, 6808, "Meta 요청 한도에 도달했습니다. 잠시 후 다시 시도해 주세요."),
    PUBLISH_REJECTED(422, 6810, "Meta가 광고 변경을 받지 않았습니다. 광고 계정과 페이지 권한, 일 예산을 확인해 주세요."),
    UPSTREAM_FAILURE(502, 6809, "Meta 광고 데이터를 불러오지 못했습니다. 잠시 후 다시 시도해 주세요.");

    private final Integer httpStatusCode;
    private final Integer code;
    private final String description;
}
