package com.orinan.db.metaad;

import com.orinan.db.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "meta_ad_deployments", uniqueConstraints = @UniqueConstraint(columnNames = {"workspace_id", "local_ad_id"}))
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class MetaAdDeploymentEntity extends BaseEntity {

    public enum State { QUEUED, BUILDING, READY, LIVE, REVIEWING, SWITCHING, FAILED }

    @Column(nullable = false)
    private Long workspaceId;

    @Column(nullable = false)
    private Long localAdId;

    private Long imageId;

    @Column(length = 40, nullable = false)
    private String accountId;

    @Column(length = 40, nullable = false)
    private String pageId;

    @Column(length = 3, nullable = false)
    private String currency;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal dailyBudget;

    @Column(length = 120, nullable = false)
    private String name;

    @Column(length = 500, nullable = false)
    private String productBrief;

    @Column(length = 2048, nullable = false)
    private String destinationUrl;

    @Column(length = 80)
    private String headline;

    @Column(length = 500)
    private String primaryText;

    @Column(length = 20)
    private String optimizationGoal;

    @Column(length = 20)
    private String placement;

    @Column(length = 20)
    private String callToAction;

    @Column(length = 2)
    private String country;

    @Column(length = 40)
    private String campaignId;

    @Column(length = 40)
    private String adSetId;

    @Column(length = 40)
    private String activeAdId;

    @Column(length = 40)
    private String candidateAdId;

    @Column(length = 36)
    private String leaseKey;

    private Instant leaseUntil;
    private Instant activeSince;
    private Instant candidateSince;
    private Instant candidateSubmittedAt;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private State state;

    private LocalDate lastCheckedDate;
    private Long lastImpressions;
    private Long lastLinkClicks;

    @Column(precision = 14, scale = 4)
    private BigDecimal lastSpend;

    @Column(length = 300)
    private String lastError;
}
