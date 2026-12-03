package com.orinan.api.domain.user.service;

import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.user.error.UserErrorCode;
import com.orinan.db.crypto.SearchHashEncoder;
import com.orinan.db.user.UserEntity;
import com.orinan.db.user.UserRepository;
import lombok.RequiredArgsConstructor;
import com.orinan.db.user.enums.UserStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

    private final SearchHashEncoder searchHashEncoder;
    private final UserRepository userRepository;

    public UserEntity save(UserEntity entity){
        if (userRepository.existsByEmailSearchHash(entity.getEmailSearchHash())) {
            throw new ApiException(UserErrorCode.EMAIL_ALREADY_EXISTS);
        }
        try {
            return userRepository.saveAndFlush(entity);
        } catch (DataIntegrityViolationException exception) {
            if (userRepository.existsByEmailSearchHash(entity.getEmailSearchHash())) {
                throw new ApiException(UserErrorCode.EMAIL_ALREADY_EXISTS);
            }
            throw exception;
        }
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

    @Override
    public UserDetails loadUserByUsername(@NonNull String username) throws UsernameNotFoundException {
        String searchHash = searchHashEncoder.encode(username.trim());
        // 로그인에서 회원이 없는 경우는 서버 오류가 아닌 인증 실패로 전달합니다.
        var userEntity = userRepository.findFirstByEmailSearchHash(searchHash)
                .orElseThrow(() -> new UsernameNotFoundException(UserErrorCode.USER_NOT_FOUND.getDescription()));
        if (userEntity.getEmail() == null || userEntity.getPassword() == null)
            throw new UsernameNotFoundException("사용자가 존재하지 않습니다");
        return User.builder()
                .username(userEntity.getEmail())
                .password(userEntity.getPassword())
                .roles(String.valueOf(userEntity.getRole()))
                .disabled(userEntity.getStatus() != UserStatus.REGISTERED)
                .build();
    }
}
