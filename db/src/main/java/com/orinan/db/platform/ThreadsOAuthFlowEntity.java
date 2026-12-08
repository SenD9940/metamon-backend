package com.orinan.db.platform;

import com.orinan.db.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "threads_oauth_flows")
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class ThreadsOAuthFlowEntity extends BaseEntity {

    @Column(nullable = false, unique = true)
    private Long workspaceId;

    @Column(nullable = false)
    private Long userId;

    @ToString.Exclude
    @Column(nullable = false, length = 64)
    private String stateHash;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    @Column(nullable = false)
    private boolean claimed;
}
