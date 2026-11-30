package com.orinan.api.domain.token.business;


import com.orinan.api.common.annotation.Business;
import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.token.controller.v1.model.AccessTokenResponse;
import com.orinan.api.domain.token.converter.AccessTokenConverter;
import com.orinan.api.domain.token.error.RefreshTokenErrorCode;
import com.orinan.api.domain.token.provider.TokenProvider;
import com.orinan.api.domain.token.service.RefreshTokenService;
import com.orinan.db.crypto.SearchHashEncoder;
import com.orinan.db.user.enums.UserStatus;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Objects;

@Business
@RequiredArgsConstructor
public class TokenBusiness {

    private final RefreshTokenService refreshTokenService;
    private final AccessTokenConverter accessTokenConverter;
    private final TokenProvider tokenProvider;
    private final SearchHashEncoder searchHashEncoder;

    @Transactional(readOnly = true)
    public AccessTokenResponse refresh(String refreshToken){
        Claims claims;

        try{
            claims = tokenProvider.getClaims(refreshToken);
        } catch (Exception e){
            throw new ApiException(RefreshTokenErrorCode.INVALID_TOKEN_ERROR);
        }

        String tokenType = claims.get("tokenType", String.class);
        if(!"REFRESH".equals(tokenType)){
            throw new ApiException(RefreshTokenErrorCode.BAD_REQUEST);
        }

        var refreshTokenEntity = refreshTokenService.findFirstByTokenHash(searchHashEncoder.encode(refreshToken));
        if(!Boolean.FALSE.equals(refreshTokenEntity.getIsExpired()) || LocalDateTime.now().isAfter(refreshTokenEntity.getExpireAt())) {
            throw new ApiException(RefreshTokenErrorCode.REFRESH_TOKEN_EXPIRED);
        }
        String email = claims.getSubject();
        String role = claims.get("role", String.class);

        var user = refreshTokenEntity.getUser();
        if (user == null || user.getStatus() != UserStatus.REGISTERED
                || email == null || !Objects.equals(searchHashEncoder.encode(email), user.getEmailSearchHash())
                || !(Objects.equals(role, user.getRole().name()) || Objects.equals(role, "ROLE_" + user.getRole().name()))) {
            throw new ApiException(RefreshTokenErrorCode.INVALID_TOKEN_ERROR);
        }
        String newAccessToken = tokenProvider.createAccessToken(email, role);
        return accessTokenConverter.toResponse(newAccessToken);

    }
}
