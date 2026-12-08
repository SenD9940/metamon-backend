package com.orinan.api.domain.metaad.business;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

final class MetaAiAdName {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private MetaAiAdName() {
    }

    static String create(String name) {
        String prefix = "AI_" + LocalDate.now(SEOUL).format(DateTimeFormatter.BASIC_ISO_DATE) + "_";
        int available = 100 - prefix.length();
        return prefix + name.substring(0, name.offsetByCodePoints(0, Math.min(available, name.codePointCount(0, name.length()))));
    }

    static boolean isAi(String name) {
        return name != null && name.startsWith("AI_");
    }
}
