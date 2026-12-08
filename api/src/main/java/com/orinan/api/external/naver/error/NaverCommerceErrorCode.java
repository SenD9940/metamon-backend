package com.orinan.api.external.naver.error;

import com.orinan.api.common.code.CodeIfs;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum NaverCommerceErrorCode implements CodeIfs {
    TOKEN_REJECTED(422, 7101, "네이버 인증에 실패했어요. 커머스API센터의 애플리케이션 ID, 시크릿과 API 호출 IP를 확인해 주세요."),
    TOKEN_EXPIRED(422, 7102, "네이버 API 인증이 만료됐어요. 연결 정보를 확인해 주세요."),
    ACCESS_DENIED(422, 7103, "네이버 API가 접근을 거부했어요. 커머스API센터에서 요청한 API의 권한과 메타몬 서버의 호출 IP를 확인해 주세요."),
    QUERY_REJECTED(422, 7104, "네이버가 조회 조건을 받아들이지 않았어요. 검색 조건과 조회 기간을 확인해 주세요."),
    RATE_LIMITED(429, 7105, "네이버 API의 조회 한도에 도달했어요. 잠시 후 다시 시도해 주세요."),
    UNAVAILABLE(502, 7106, "네이버 커머스 API 응답을 읽을 수 없어요. 잠시 후 다시 시도해 주세요."),
    TIMEOUT(504, 7107, "네이버 커머스 API에 연결하지 못했어요. 잠시 후 다시 시도해 주세요.");

    private final Integer httpStatusCode;
    private final Integer code;
    private final String description;
}
