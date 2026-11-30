package com.orinan.api.login;

import com.orinan.api.common.security.writer.SecurityResponseWriter;
import com.orinan.api.domain.token.converter.RefreshTokenConverter;
import com.orinan.api.domain.token.provider.TokenProvider;
import com.orinan.api.domain.token.service.RefreshTokenService;
import com.orinan.api.domain.user.service.UserService;
import com.orinan.db.crypto.SearchHashEncoder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Component
@RequiredArgsConstructor
public class LoginSuccessHandler implements AuthenticationSuccessHandler {

    private final SearchHashEncoder searchHashEncoder;
    private final TokenProvider tokenProvider;
    private final UserService userService;
    private final RefreshTokenService refreshTokenService;
    private final RefreshTokenConverter refreshTokenConverter;
    private final SecurityResponseWriter securityResponseWriter;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException {

        String email = authentication.getName();

        String role = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(authority -> authority.startsWith("ROLE_"))
                .findFirst()
                .orElseThrow(() ->
                        new IllegalStateException("사용자 역할이 없습니다.")
                );

        String accessToken =
                tokenProvider.createAccessToken(email, role);

        String refreshToken =
                tokenProvider.createRefreshToken(email, role);

        // JWT 만료 시각 → UTC 기준 LocalDateTime
        var claims = tokenProvider.getClaims(refreshToken);

        LocalDateTime expireAt = LocalDateTime.ofInstant(
                claims.getExpiration().toInstant(),
                ZoneOffset.UTC
        );

        var userEntity = userService.findByEmailSearchHashWithThrow(
                searchHashEncoder.encode(email)
        );
        var refreshTokenHash = searchHashEncoder.encode(refreshToken);
        var refreshTokenEntity = refreshTokenConverter.toEntity(refreshTokenHash);

        refreshTokenEntity.setUser(userEntity);
        refreshTokenEntity.setIsExpired(false);
        refreshTokenEntity.setExpireAt(expireAt);

        refreshTokenService.save(refreshTokenEntity);

        securityResponseWriter.writeSuccess(
                response,
                new LoginTokenResponse(accessToken, refreshToken)
        );
    }

    public record LoginTokenResponse(
            String accessToken,
            String refreshToken
    ) {}
}