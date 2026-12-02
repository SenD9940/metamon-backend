package com.orinan.api.domain.user.controller;

import com.orinan.api.common.api.Api;
import com.orinan.api.domain.user.business.UserBusiness;
import com.orinan.api.domain.user.controller.model.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserApiController {

    private final UserBusiness userBusiness;

    @GetMapping("/me")
    public Api<UserResponse> me(
            @AuthenticationPrincipal String email
    ){
        var response = userBusiness.me(email);
        return Api.OK(response);
    }
}
