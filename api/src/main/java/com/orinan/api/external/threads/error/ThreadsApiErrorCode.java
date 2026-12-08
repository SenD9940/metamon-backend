package com.orinan.api.external.threads.error;

import com.orinan.api.common.code.CodeIfs;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ThreadsApiErrorCode implements CodeIfs {
    NOT_CONFIGURED(503, 7201, "Threads 앱 설정이 필요해요. 메타몬 운영팀에 문의해 주세요."),
    RECONNECT_REQUIRED(422, 7202, "Threads 인증이 만료되었거나 취소됐어요. 계정을 다시 연결해 주세요."),
    PERMISSION_REQUIRED(422, 7203, "Threads에서 API 권한을 승인해 주세요. 앱의 테스트 계정과 권한 설정도 확인해 주세요."),
    REQUEST_REJECTED(422, 7204, "Threads가 요청을 승인하지 않았어요. 입력값과 계정 상태를 확인해 주세요."),
    RATE_LIMITED(429, 7205, "Threads API 요청 한도에 도달했어요. 잠시 후 다시 시도해 주세요."),
    UNAVAILABLE(502, 7206, "Threads가 응답하지 않거나 응답을 읽을 수 없어요."),
    PUBLISH_UNCERTAIN(502, 7207, "Threads에서 발행 결과를 확인해 주세요. 같은 글을 다시 발행하기 전에 게시글 목록을 새로고침하세요."),
    INVALID_SIGNED_REQUEST(400, 7208, "Threads 요청의 서명을 확인할 수 없어요.");

    private final Integer httpStatusCode;
    private final Integer code;
    private final String description;
}
