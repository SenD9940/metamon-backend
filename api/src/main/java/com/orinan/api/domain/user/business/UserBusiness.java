package com.orinan.api.domain.user.business;

import com.orinan.api.common.annotation.Business;
import com.orinan.api.domain.user.controller.v1.model.UserRegisterRequest;
import com.orinan.api.domain.user.controller.v1.model.UserResponse;
import com.orinan.api.domain.user.converter.UserConverter;
import com.orinan.api.domain.user.service.UserService;
import com.orinan.db.crypto.SearchHashEncoder;
import com.orinan.db.user.enums.UserRole;
import com.orinan.db.user.enums.UserStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.nio.charset.StandardCharsets;
import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.user.error.UserErrorCode;

@Business
@RequiredArgsConstructor
public class UserBusiness {

    private final UserConverter userConverter;
    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final SearchHashEncoder searchHashEncoder;

    public UserResponse register(UserRegisterRequest request){
        if (request.getPassword().length() < 8 || request.getPassword().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ApiException(UserErrorCode.INVALID_PASSWORD);
        }
        var newEntity = userConverter.toEntity(request);
        newEntity.setPassword(passwordEncoder.encode(request.getPassword()));
        newEntity.setEmailSearchHash(searchHashEncoder.encode(request.getEmail()));
        newEntity.setRole(UserRole.USER);
        newEntity.setStatus(UserStatus.REGISTERED);
        newEntity.setRegisteredAt(LocalDateTime.now());
        var savedEntity = userService.save(newEntity);
        return userConverter.toResponse(savedEntity);
    }

    public UserResponse me(String email) {
        var userEntity = userService.findByEmailSearchHashWithThrow(searchHashEncoder.encode(email));
        return userConverter.toResponse(userEntity);
    }
}
