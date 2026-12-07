package com.orinan.db.studio;

import com.orinan.db.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "creative_drafts")
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class DraftEntity extends BaseEntity {

    @Column(nullable = false)
    private Long workspaceId;

    public enum Format { SQUARE, VERTICAL, HORIZONTAL }

    @Column(length = 50, nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private Format format;

    @Column(length = 500, nullable = false)
    private String copy;

    @Column(nullable = false)
    private LocalDateTime at;

    @Column(unique = true)
    private Long imageId;
}
