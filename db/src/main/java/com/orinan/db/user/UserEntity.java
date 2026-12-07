package com.orinan.db.user;

import com.orinan.db.BaseEntity;
import com.orinan.db.crypto.DataCryptConverter;
import com.orinan.db.user.enums.UserRole;
import com.orinan.db.user.enums.UserStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "users")
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
public class UserEntity extends BaseEntity {

    @Convert(converter = DataCryptConverter.class)
    @Column(length = 512, nullable = false)
    private String email;

    @Column(length = 64, nullable = false)
    private String emailSearchHash;

    @Column(length = 512, nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(length = 30, nullable = false)
    private UserStatus status;

    @Enumerated(EnumType.STRING)
    @Column(length = 10, nullable = false)
    private UserRole role;

    @Column(length = 100, nullable = false)
    private String name;

    private LocalDateTime registeredAt;

    private LocalDateTime unRegisteredAt;

    private LocalDateTime updatedAt;

    private LocalDateTime lastLoginAt;

    private Boolean emailUpdates;

    private Boolean weeklyDigest;

    private Boolean showRecentActivity;

    private Integer adminPageSize;
}
