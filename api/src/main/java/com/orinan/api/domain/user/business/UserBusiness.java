package com.orinan.api.domain.user.business;

import com.orinan.api.common.annotation.Business;
import com.orinan.api.domain.activity.business.ActivityBusiness;
import com.orinan.api.domain.user.controller.model.UserProfileRequest;
import com.orinan.api.domain.user.controller.model.UserPreferences;
import com.orinan.db.activity.ActivityEntity;
import org.springframework.transaction.annotation.Transactional;
import com.orinan.api.domain.user.controller.model.UserRegisterRequest;
import com.orinan.api.domain.user.controller.model.UserResponse;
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
    private final ActivityBusiness activityBusiness;

    @Transactional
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
        activityBusiness.record(null, ActivityEntity.Kind.USER, "신규 회원 가입", savedEntity.getName());
        return userConverter.toResponse(savedEntity);
    }

    public UserResponse me(String email) {
        var userEntity = userService.findByEmailSearchHashWithThrow(searchHashEncoder.encode(email));
        return userConverter.toResponse(userEntity);
    }

    @Transactional
    public UserResponse updateProfile(String email, UserProfileRequest request) {
        var user = userService.lockByEmailSearchHash(searchHashEncoder.encode(email));
        user.setName(request.name().trim());
        user.setUpdatedAt(LocalDateTime.now());
        return userConverter.toResponse(userService.update(user));
    }

    public UserPreferences preferences(String email) {
        return userConverter.toPreferences(userService.findByEmailSearchHashWithThrow(searchHashEncoder.encode(email)));
    }

    @Transactional
    public UserPreferences updatePreferences(String email, UserPreferences request) {
        var user = userService.lockByEmailSearchHash(searchHashEncoder.encode(email));
        user.setEmailUpdates(request.emailUpdates());
        user.setWeeklyDigest(request.weeklyDigest());
        user.setUpdatedAt(LocalDateTime.now());
        return userConverter.toPreferences(userService.update(user));
    }
}
