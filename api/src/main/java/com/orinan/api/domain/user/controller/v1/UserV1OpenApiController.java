package com.orinan.api.domain.user.controller.v1;

import com.orinan.api.common.api.Api;
import com.orinan.api.domain.user.business.UserBusiness;
import com.orinan.api.domain.user.controller.v1.model.UserRegisterRequest;
import com.orinan.api.domain.user.controller.v1.model.UserResponse;
import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/open-api/v1/users")
@RequiredArgsConstructor
public class UserV1OpenApiController {

    private final UserBusiness userBusiness;


    @PostMapping("/register")
    public Api<UserResponse> register(
            // 잘못된 입력은 DB 저장 전에 400 Bad Request로 반환합니다.
            @Valid @RequestBody UserRegisterRequest request
    ){
        var response = userBusiness.register(request);
        return Api.OK(response);
    }


}
