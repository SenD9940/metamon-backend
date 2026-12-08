package com.orinan.api.domain.naver.error;

import com.orinan.api.common.code.CodeIfs;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum NaverConnectionErrorCode implements CodeIfs {
    NOT_CONNECTED(404, 7111, "네이버 스마트스토어 계정을 먼저 연결해 주세요."),
    USE_NAVER_COMMERCE(400, 7112, "스마트스토어 화면에서 커머스API 계정을 연결하거나 조회해 주세요."),
    DATE_INVALID(400, 7113, "한국 시간 기준 오늘까지의 주문일을 선택해 주세요."),
    REPORT_PERIOD_INVALID(400, 7114, "시작일부터 한 달 이내의 조회 기간을 선택해 주세요."),
    SALES_PERIOD_INVALID(400, 7115, "매출은 전월 말일까지 한 달 이내의 기간을 조회할 수 있어요."),
    CONNECTION_CHANGED(409, 7116, "스마트스토어 연결 정보가 변경됐어요. 다시 조회해 주세요.");

    private final Integer httpStatusCode;
    private final Integer code;
    private final String description;
}
