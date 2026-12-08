package com.orinan.api.domain.studio.error;

import com.orinan.api.common.code.CodeIfs;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum DraftErrorCode implements CodeIfs {

    IMAGE_NOT_FOUND(404, 6604, "소재 이미지를 찾을 수 없습니다."),
    PRODUCT_IMAGE_NOT_FOUND(404, 6605, "이 워크스페이스에서 제품 이미지를 찾을 수 없습니다."),
    INVALID_PRODUCT_IMAGE(400, 6601, "한 변이 4,096픽셀 이하이고 8MB 이하인 PNG 또는 JPEG 이미지를 등록해 주세요."),
    IMAGE_EXPIRED(410, 6610, "미리보기 보관 시간이 지났습니다. 이미지를 다시 만들어 주세요."),
    FORMAT_MISMATCH(400, 6600, "생성한 이미지의 소재 형식이 일치하지 않습니다.");

    private final Integer httpStatusCode;
    private final Integer code;
    private final String description;
}
