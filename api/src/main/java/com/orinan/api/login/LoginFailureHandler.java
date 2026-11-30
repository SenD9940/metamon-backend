package com.orinan.api.login;

import com.orinan.api.common.security.error.SecurityErrorCode;
import com.orinan.api.common.security.exception.SecurityException;
import com.orinan.api.common.security.writer.SecurityResponseWriter;
import com.orinan.api.domain.user.error.UserErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

// 프로젝트의 실제 ErrorCode enum을 import하세요.

@Component
@RequiredArgsConstructor
public class LoginFailureHandler implements AuthenticationFailureHandler {

    private final SecurityResponseWriter securityResponseWriter;

    @Override
    public void onAuthenticationFailure(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception
    ) throws IOException {

        // 가입되지 않은 이메일은 요청한 사용자 없음 메시지로 응답합니다.
        if (exception instanceof UsernameNotFoundException) {
            securityResponseWriter.writeError(
                    response,
                    HttpServletResponse.SC_UNAUTHORIZED,
                    UserErrorCode.USER_NOT_FOUND,
                    UserErrorCode.USER_NOT_FOUND.getDescription()
            );
            return;
        }

        // 허용되지 않은 역할을 가진 계정의 로그인 거부를 처리합니다.
        if (exception instanceof SecurityException) {
            securityResponseWriter.writeError(
                    response,
                    HttpServletResponse.SC_FORBIDDEN,
                    SecurityErrorCode.FORBIDDEN,
                    "USER 또는 ADMIN 권한의 계정만 로그인할 수 있습니다."
            );
            return;
        }

        if (exception instanceof DisabledException) {
            securityResponseWriter.writeError(response, HttpServletResponse.SC_FORBIDDEN,
                    SecurityErrorCode.FORBIDDEN, "승인 대기 또는 이용 불가 계정입니다. 관리자 승인을 확인해 주세요.");
            return;
        }

        // DB 오류 등 인증 처리 과정의 서버 오류
        if (exception instanceof AuthenticationServiceException) {
            securityResponseWriter.writeError(
                    response,
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    SecurityErrorCode.INTERNAL_SERVER_ERROR,
                    "로그인 처리 중 오류가 발생했습니다."
            );
            return;
        }

        // 비밀번호 불일치 등 나머지 인증 실패를 처리합니다.
        securityResponseWriter.writeError(
                response,
                HttpServletResponse.SC_UNAUTHORIZED,
                SecurityErrorCode.UNAUTHORIZED,
                "이메일 또는 비밀번호가 일치하지 않습니다."
        );
    }
}
