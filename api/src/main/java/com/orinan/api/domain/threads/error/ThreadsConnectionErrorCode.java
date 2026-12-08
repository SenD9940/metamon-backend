package com.orinan.api.domain.threads.error;

import com.orinan.api.common.code.CodeIfs;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ThreadsConnectionErrorCode implements CodeIfs {
    NOT_CONNECTED(404, 7211, "Threads 계정을 먼저 연결해 주세요."),
    OAUTH_SESSION_INVALID(400, 7212, "Threads 인증 요청이 만료됐거나 이미 사용되었어요. 계정 연결을 다시 시작해 주세요."),
    USE_THREADS(400, 7213, "Threads 화면에서 계정을 연결하거나 게시글을 조회해 주세요."),
    CONTENT_TOO_LONG(400, 7214, "Threads 게시글은 500자까지 작성할 수 있어요. 이모지는 UTF-8 바이트 수로 계산해요."),
    CONNECTION_CHANGED(409, 7215, "Threads 연결이 바뀌었어요. 화면을 새로고침한 뒤 다시 시도해 주세요.");

    private final Integer httpStatusCode;
    private final Integer code;
    private final String description;
}
