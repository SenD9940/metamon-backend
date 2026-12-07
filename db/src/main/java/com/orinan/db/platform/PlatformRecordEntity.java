package com.orinan.db.platform;

import com.orinan.db.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "platform_records")
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class PlatformRecordEntity extends BaseEntity {

    public enum Kind { CAMPAIGN, AD_SET, AD, ORDER, PRODUCT, POST }
    public enum Objective { AWARENESS, TRAFFIC, ENGAGEMENT, LEADS, APP_PROMOTION, SALES }
    public enum Placement { AUTOMATIC, FEED, STORIES, REELS }

    @Column(nullable = false)
    private Long workspaceId;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private Platform platform;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private Kind kind;

    @Column(length = 100, nullable = false)
    private String name;

    @Column(length = 30, nullable = false)
    private String status;

    private Long amount;

    @Column(length = 500, name = "body")
    private String content;

    private Long parentId;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Objective objective;

    private Long dailyBudget;

    @Column(length = 80)
    private String region;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Placement placement;

    private LocalDate startDate;

    private LocalDate endDate;

    @Column(length = 100)
    private String headline;

    @Column(length = 2048)
    private String destinationUrl;

    private Long creativeDraftId;

    @Column(nullable = false)
    private LocalDateTime at;
}
