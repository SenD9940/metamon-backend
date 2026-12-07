package com.orinan.db.support;

import com.orinan.db.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "support_tickets")
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class TicketEntity extends BaseEntity {

    @Column(nullable = false)
    private Long workspaceId;

    public enum Category { PLATFORM, BILLING, WORKSPACE, OTHER }
    public enum Status { RECEIVED, ANSWERED }

    @Column(length = 80, nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private Category category;

    @Column(length = 2000, nullable = false)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private Status status;

    @Column(length = 2000)
    private String answer;

    private LocalDateTime answeredAt;

    @Column(nullable = false)
    private LocalDateTime at;
}
