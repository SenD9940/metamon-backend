package com.orinan.api.domain.token.provider;


import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Date;
import java.util.UUID;

@Component
public class TokenProvider {

    @Value("${token.secret.key}")
    private String base64key;

    @Value("${token.access-token.plus-hour}")
    private Integer accessTokenPlusHour;

    @Value("${token.refresh-token.plus-hour}")
    private Integer refreshTokenPlusHour;

    private SecretKey getSigningKey() {
        byte[] keyBytes = Base64.getDecoder().decode(base64key);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String createAccessToken(
            String email,
            String role
    ) {
        var now = Instant.now();
        var expireAt = now.plus(accessTokenPlusHour, ChronoUnit.HOURS);

        return Jwts.builder()
                .subject(email)
                .issuedAt(Date.from(now))
                .claim("role", role)
                .claim("tokenType", "ACCESS")
                .expiration(Date.from(expireAt))
                .signWith(getSigningKey())
                .compact();
    }

    public String createRefreshToken(String email, String role) {

        var now = Instant.now();
        var expireAt = now.plus(refreshTokenPlusHour, ChronoUnit.HOURS);

        return Jwts.builder()
                .subject(email)
                .claim("role", role)
                .claim("tokenType", "REFRESH")
                .id(UUID.randomUUID().toString())
                .issuedAt(Date.from(now))
                .expiration(Date.from(expireAt))
                .signWith(getSigningKey())
                .compact();
    }

    public Claims getClaims(String token){
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
