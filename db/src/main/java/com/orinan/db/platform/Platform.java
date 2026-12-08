package com.orinan.db.platform;

import java.util.Set;

public enum Platform {
    // Existing databases can contain the retired store values.
    META, THREADS, NAVER, IMWEB, COUPANG;

    public static final Set<Platform> SUPPORTED = Set.of(META, THREADS, NAVER);
}
