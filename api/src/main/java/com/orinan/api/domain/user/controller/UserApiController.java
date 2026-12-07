package com.orinan.api.domain.user.controller;

import com.orinan.api.common.api.Api;
import com.orinan.api.domain.user.business.UserBusiness;
import com.orinan.api.domain.user.controller.model.UserResponse;
import com.orinan.api.domain.user.controller.model.UserProfileRequest;
import com.orinan.api.domain.user.controller.model.UserPreferences;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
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

    @PutMapping("/me")
    public Api<UserResponse> updateProfile(@AuthenticationPrincipal String email, @Valid @RequestBody UserProfileRequest request) {
        return Api.OK(userBusiness.updateProfile(email, request));
    }

    @GetMapping("/me/preferences")
    public Api<UserPreferences> preferences(@AuthenticationPrincipal String email) {
        return Api.OK(userBusiness.preferences(email));
    }

    @PutMapping("/me/preferences")
    public Api<UserPreferences> updatePreferences(@AuthenticationPrincipal String email, @Valid @RequestBody UserPreferences request) {
        return Api.OK(userBusiness.updatePreferences(email, request));
    }
}
