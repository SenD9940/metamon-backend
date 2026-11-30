package com.orinan.api.domain.token.converter;

import com.orinan.api.common.annotation.Converter;
import com.orinan.api.domain.token.controller.v1.model.AccessTokenResponse;

@Converter
public class AccessTokenConverter {

    public AccessTokenResponse toResponse(String accessToken){
        return AccessTokenResponse.builder()
                .accessToken(accessToken)
                .build();
    }
}
