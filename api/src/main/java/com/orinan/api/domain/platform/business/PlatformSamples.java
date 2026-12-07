package com.orinan.api.domain.platform.business;

import com.orinan.db.platform.Platform;
import com.orinan.db.platform.PlatformRecordEntity;
import com.orinan.db.platform.PlatformRecordEntity.Kind;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.IntStream;

import static com.orinan.db.platform.PlatformRecordEntity.Kind.*;

final class PlatformSamples {

    private PlatformSamples() {
    }

    static List<PlatformRecordEntity> records(Long workspaceId, Platform platform, LocalDateTime now) {
        List<Sample> samples = switch (platform) {
            case META -> List.of(new Sample(CAMPAIGN, "겨울 신제품 프로모션", "진행 중", 3218400L),
                    new Sample(CAMPAIGN, "브랜드 인지도 캠페인", "진행 중", 1590600L),
                    new Sample(CAMPAIGN, "장바구니 리타게팅", "일시 중지", 975000L));
            case THREADS -> List.of(new Sample(POST, "메타몬 팀의 일하는 방식", "목업 발행", null),
                    new Sample(POST, "겨울 신제품을 소개합니다", "목업 발행", null));
            case NAVER -> List.of(new Sample(ORDER, "데일리 코튼 파우치 외 1건", "결제 완료", 42900L),
                    new Sample(ORDER, "오브제 머그 세트", "배송 중", 36000L),
                    new Sample(ORDER, "시그니처 드립백 10개입", "배송 완료", 18000L),
                    new Sample(PRODUCT, "데일리 코튼 파우치", "판매 중", 19900L),
                    new Sample(PRODUCT, "오브제 머그 세트", "판매 중", 36000L),
                    new Sample(PRODUCT, "리유저블 토트백", "품절", 25000L));
            case IMWEB -> List.of(new Sample(ORDER, "시즌 리빙 세트", "결제 완료", 58000L),
                    new Sample(ORDER, "스튜디오 블렌드 캔들", "배송 중", 32000L),
                    new Sample(PRODUCT, "스튜디오 블렌드 캔들", "판매 중", 32000L));
            case COUPANG -> List.of(new Sample(ORDER, "코튼 타월 4장 세트", "배송 중", 29900L),
                    new Sample(PRODUCT, "코튼 타월 4장 세트", "판매 중", 29900L),
                    new Sample(PRODUCT, "주방 수납 바구니", "판매 중", 18900L));
        };
        return IntStream.range(0, samples.size()).<PlatformRecordEntity>mapToObj(index -> {
            var sample = samples.get(index);
            return PlatformRecordEntity.builder().workspaceId(workspaceId).platform(platform).kind(sample.kind())
                    .name(sample.name()).status(sample.status()).amount(sample.amount()).at(now.minusDays(index)).build();
        }).toList();
    }

    private record Sample(Kind kind, String name, String status, Long amount) {
    }
}
