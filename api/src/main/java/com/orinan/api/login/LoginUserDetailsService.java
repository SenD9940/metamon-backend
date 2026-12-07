package com.orinan.api.login;

import com.orinan.api.domain.user.error.UserErrorCode;
import com.orinan.api.domain.user.service.UserService;
import com.orinan.db.crypto.SearchHashEncoder;
import com.orinan.db.user.enums.UserStatus;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LoginUserDetailsService implements UserDetailsService {

    private final UserService userService;
    private final SearchHashEncoder searchHashEncoder;

    @Override
    public UserDetails loadUserByUsername(@NonNull String username) {
        var user = userService.findByEmailSearchHash(searchHashEncoder.encode(username.trim()))
                .orElseThrow(() -> new UsernameNotFoundException(UserErrorCode.USER_NOT_FOUND.getDescription()));
        if (user.getEmail() == null || user.getPassword() == null) {
            throw new UsernameNotFoundException(UserErrorCode.USER_NOT_FOUND.getDescription());
        }
        return User.builder().username(user.getEmail()).password(user.getPassword()).roles(user.getRole().name())
                .disabled(user.getStatus() != UserStatus.REGISTERED).build();
    }
}
