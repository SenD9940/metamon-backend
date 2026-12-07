package com.orinan.api.domain.token.controller;

import com.orinan.api.common.api.Api;
import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.token.error.RefreshTokenErrorCode;
import com.orinan.api.domain.token.business.TokenBusiness;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/open-api/tokens")
@RequiredArgsConstructor
public class TokenOpenApiController {

    private final TokenBusiness tokenBusiness;

    @PostMapping("/logout")
    public Api<Void> logout(@RequestHeader(name = "Authorization") String authorization) {
        tokenBusiness.logout(bearerToken(authorization));
        return Api.OK(null);
    }

    @GetMapping("/refresh")
    public Api<AccessTokenResponse> refresh(
            @RequestHeader(name = "Authorization") String authorization
    ){
        return Api.OK(tokenBusiness.refresh(bearerToken(authorization)));
    }

    private String bearerToken(String authorization) {
        if (!authorization.startsWith("Bearer ") || authorization.length() == 7) {
            throw new ApiException(RefreshTokenErrorCode.BAD_REQUEST);
        }
        return authorization.substring(7);
    }
}
