package com.orinan.api.external.openai.error;

import com.orinan.api.common.code.CodeIfs;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum OpenAiImageErrorCode implements CodeIfs {

    NOT_CONFIGURED(503, 6701, "이미지 생성에 필요한 OpenAI 설정이 아직 등록되지 않았습니다."),
    PROVIDER_ERROR(502, 6702, "OpenAI에서 이미지를 받아오지 못했습니다. 잠시 후 다시 시도해 주세요."),
    PROVIDER_TIMEOUT(504, 6703, "이미지 생성 응답 시간이 초과되었습니다. 잠시 후 다시 시도해 주세요."),
    RATE_LIMITED(429, 6704, "OpenAI 이미지 생성 요청 한도를 초과했습니다. 잠시 후 다시 시도해 주세요."),
    CONTENT_REJECTED(422, 6705, "입력 내용으로 이미지를 생성할 수 없습니다. 상품 설명을 수정해 주세요.");

    private final Integer httpStatusCode;
    private final Integer code;
    private final String description;
}
