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
@Table(name = "platform_connections", uniqueConstraints = @UniqueConstraint(columnNames = {"workspace_id", "platform"}))
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class PlatformConnectionEntity extends BaseEntity {

    @Column(nullable = false)
    private Long workspaceId;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private Platform platform;

    @Column(length = 200, nullable = false)
    private String account;

    @Column(nullable = false)
    private LocalDateTime linkedAt;

    @Column(length = 40)
    private String externalAccountId;

    @Column(length = 3)
    private String currency;

    private Long authorizedUserId;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @Convert(converter = DataCryptConverter.class)
    @Column(length = 8192)
    private String accessToken;

    private LocalDateTime tokenExpiresAt;
}
