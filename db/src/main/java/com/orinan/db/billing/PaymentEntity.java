package com.orinan.db.billing;

import com.orinan.db.BaseEntity;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "payments")
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class PaymentEntity extends BaseEntity {

    @Column(nullable = false)
    private Long workspaceId;

    public enum Method { CARD, TRANSFER }

    @Column(nullable = false)
    private int amount;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private Method method;

    @Column(nullable = false)
    private LocalDateTime expiresAt;

    @Column(nullable = false)
    private LocalDateTime at;
}
