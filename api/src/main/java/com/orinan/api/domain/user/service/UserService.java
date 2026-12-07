package com.orinan.api.domain.user.service;

import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.user.error.UserErrorCode;
import com.orinan.db.user.UserEntity;
import com.orinan.db.user.UserRepository;
import lombok.RequiredArgsConstructor;
import com.orinan.db.user.enums.UserStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public UserEntity save(UserEntity entity){
        if (userRepository.existsByEmailSearchHash(entity.getEmailSearchHash())) {
            throw new ApiException(UserErrorCode.EMAIL_ALREADY_EXISTS);
        }
        try {
            return userRepository.saveAndFlush(entity);
        } catch (DataIntegrityViolationException exception) {
            if (exception.getMostSpecificCause() instanceof SQLException sql
                    && (sql.getErrorCode() == 1062 || "23505".equals(sql.getSQLState()))) {
                throw new ApiException(UserErrorCode.EMAIL_ALREADY_EXISTS);
            }
            throw exception;
        }
    }

    public Optional<UserEntity> findByEmailSearchHash(String hash) {
        return userRepository.findFirstByEmailSearchHash(hash);
    }

    public UserEntity lockByEmailSearchHash(String hash) {
        return userRepository.findByEmailSearchHashAndStatus(hash, UserStatus.REGISTERED)
                .orElseThrow(() -> new ApiException(UserErrorCode.USER_NOT_FOUND));
    }

    public UserEntity lockById(Long id) {
        return userRepository.findFirstById(id)
                .orElseThrow(() -> new ApiException(UserErrorCode.USER_NOT_FOUND));
    }

    public UserEntity update(UserEntity entity) {
        return userRepository.save(entity);
    }

    public UserEntity findByEmailSearchHashWithThrow(String emailSearchHash){
        return userRepository.findFirstByEmailSearchHash(emailSearchHash).orElseThrow(() -> new ApiException(UserErrorCode.USER_NOT_FOUND));
    }

    public UserEntity findByUserIdAndStatusWithThrow(Long id, UserStatus status){
        return userRepository.findFirstByIdAndStatus(id, status).orElseThrow(() -> new ApiException(UserErrorCode.USER_NOT_FOUND));
    }

    public UserEntity findByUserIdWithThrow(Long id){
        return userRepository.findById(id).orElseThrow(() -> new ApiException(UserErrorCode.USER_NOT_FOUND));
    }

}
