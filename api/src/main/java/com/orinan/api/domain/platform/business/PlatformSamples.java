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
            default -> List.of();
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
