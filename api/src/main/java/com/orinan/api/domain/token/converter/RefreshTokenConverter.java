package com.orinan.api.domain.token.converter;


import com.orinan.api.common.annotation.Converter;
import com.orinan.db.refreshtoken.RefreshTokenEntity;

@Converter
public class RefreshTokenConverter {

    public RefreshTokenEntity toEntity(String tokenHash){
        return RefreshTokenEntity.builder()
                .tokenHash(tokenHash)
                .build();
    }
}
