package com.orinan.api.domain.user.converter;

import com.orinan.api.common.annotation.Converter;
import com.orinan.api.domain.user.controller.model.UserRegisterRequest;
import com.orinan.api.domain.user.controller.model.UserPreferences;
import com.orinan.api.domain.user.controller.model.UserResponse;
import com.orinan.db.user.UserEntity;

@Converter
public class UserConverter {

    public UserResponse toResponse(UserEntity entity){
        return UserResponse.builder()
                .id(entity.getId())
                .email(entity.getEmail())
                .name(entity.getName())
                .role(entity.getRole())
                .status(entity.getStatus())
                .registeredAt(entity.getRegisteredAt())
                .unRegisteredAt(entity.getUnRegisteredAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public UserPreferences toPreferences(UserEntity entity) {
        return new UserPreferences(!Boolean.FALSE.equals(entity.getEmailUpdates()), Boolean.TRUE.equals(entity.getWeeklyDigest()));
    }

    public UserEntity toEntity(UserRegisterRequest request){
        return UserEntity.builder()
                .email(request.getEmail())
                .name(request.getName())
                .build();
    }
}
