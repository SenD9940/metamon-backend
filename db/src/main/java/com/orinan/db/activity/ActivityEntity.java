package com.orinan.db.activity;

import com.orinan.db.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "activities")
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class ActivityEntity extends BaseEntity {

    public enum Kind { USER, WORKSPACE, CONNECTION, BILLING, SUPPORT, CONTENT }

    private Long workspaceId;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private Kind kind;

    @Column(length = 120, nullable = false)
    private String title;

    @Column(length = 300, nullable = false)
    private String detail;

    @Column(nullable = false)
    private LocalDateTime at;
}
