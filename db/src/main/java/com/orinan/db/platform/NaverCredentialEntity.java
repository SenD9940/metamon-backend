package com.orinan.db.platform;

import com.orinan.db.BaseEntity;
import com.orinan.db.crypto.DataCryptConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

@Data
@Entity
@Table(name = "naver_credentials")
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class NaverCredentialEntity extends BaseEntity {

    @Column(nullable = false, unique = true)
    private Long workspaceId;

    @Column(nullable = false, length = 36)
    private String revision;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @Convert(converter = DataCryptConverter.class)
    @Column(nullable = false, length = 512)
    private String clientSecret;
}
