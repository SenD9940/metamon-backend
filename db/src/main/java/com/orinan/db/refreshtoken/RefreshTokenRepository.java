package com.orinan.db.refreshtoken;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshTokenEntity, Long> {
    Optional<RefreshTokenEntity> findFirstByTokenHash(String tokenHash);

    @Modifying
    @Query("update RefreshTokenEntity token set token.isExpired = true where token.tokenHash = :hash")
    void expire(@Param("hash") String hash);

    @Modifying
    @Query("update RefreshTokenEntity token set token.isExpired = true where token.user.id = :userId")
    void expireForUser(@Param("userId") Long userId);
}
