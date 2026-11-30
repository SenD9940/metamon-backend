package com.orinan.api.domain.token.controller.v1;

import com.orinan.api.common.api.Api;
import com.orinan.api.domain.token.business.TokenBusiness;
import com.orinan.api.domain.token.controller.v1.model.AccessTokenResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/open-api/v1/tokens")
@RequiredArgsConstructor
public class TokenV1OpenApiController {

    private final TokenBusiness tokenBusiness;

    @GetMapping("/refresh")
    public Api<AccessTokenResponse> refresh(
            @RequestHeader(name = "Authorization") String authorization
    ){
        String refreshToken = authorization.substring(7);
        var response = tokenBusiness.refresh(refreshToken);
        return Api.OK(response);
    }
}
