package com.orinan.db.studio;

import com.orinan.db.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.DynamicUpdate;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "creative_draft_images")
@DynamicUpdate
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class DraftImageEntity extends BaseEntity {

    @Column(nullable = false)
    private Long workspaceId;

    @Column(nullable = false)
    private Long createdBy;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private DraftEntity.Format format;

    @Lob
    @Column(nullable = false, columnDefinition = "MEDIUMBLOB")
    private byte[] imageData;

    private LocalDateTime expiresAt;

    private Long productImageId;
}
