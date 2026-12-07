package com.orinan.api.domain.token.service;

import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.token.error.RefreshTokenErrorCode;
import com.orinan.db.refreshtoken.RefreshTokenEntity;
import com.orinan.db.refreshtoken.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    public RefreshTokenEntity save(RefreshTokenEntity entity){
        return refreshTokenRepository.save(entity);
    }

    public void expire(String tokenHash) {
        refreshTokenRepository.expire(tokenHash);
    }

    public void expireForUser(Long userId) {
        refreshTokenRepository.expireForUser(userId);
    }

    public RefreshTokenEntity findFirstByTokenHash(String tokenHash){
        return refreshTokenRepository.findFirstByTokenHash(tokenHash).orElseThrow(() -> new ApiException(RefreshTokenErrorCode.REFRESH_TOKEN_EXPIRED));
    }
}
