package com.orinan.db.platform;

import com.orinan.db.BaseEntity;
import com.orinan.db.crypto.DataCryptConverter;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "meta_oauth_flows")
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class MetaOAuthFlowEntity extends BaseEntity {

    @Column(nullable = false)
    private Long workspaceId;

    @Column(nullable = false)
    private Long userId;

    @Column(length = 64, nullable = false, unique = true)
    private String stateHash;

    @Column(nullable = false)
    private boolean claimed;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @Convert(converter = DataCryptConverter.class)
    @Column(length = 8192)
    private String accessToken;

    private LocalDateTime tokenExpiresAt;

    @Column(nullable = false)
    private LocalDateTime expiresAt;
}
