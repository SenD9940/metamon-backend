package com.orinan.api.filter.login;

import com.orinan.api.common.security.exception.SecurityException;
import com.orinan.api.domain.user.controller.v1.model.UserLoginRequest;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AbstractAuthenticationProcessingFilter;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.context.NullSecurityContextRepository;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.util.StreamUtils;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;


public class LoginFilter extends AbstractAuthenticationProcessingFilter {

    private static final RequestMatcher DEFAULT_ANT_PATH_REQUEST_MATCHER = PathPatternRequestMatcher.withDefaults()
            .matcher(HttpMethod.POST, "/open-api/users/login");
    private final JsonMapper objectMapper;

    public LoginFilter(
            AuthenticationManager authenticationManager,
            JsonMapper objectMapper,
            AuthenticationSuccessHandler successHandler,
            AuthenticationFailureHandler failureHandler
    ) {
        super(DEFAULT_ANT_PATH_REQUEST_MATCHER, authenticationManager);

        this.objectMapper = objectMapper;

        setAuthenticationSuccessHandler(successHandler);
        setAuthenticationFailureHandler(failureHandler);

        setSecurityContextRepository(new NullSecurityContextRepository());
        setAllowSessionCreation(false);
    }

    @Override
    public Authentication attemptAuthentication(HttpServletRequest request, HttpServletResponse response)
            throws AuthenticationException {
        if (!request.getMethod().equals("POST")) {
            throw new AuthenticationServiceException("Authentication method not supported: " + request.getMethod());
        }

        try {
            ServletInputStream inputStream = request.getInputStream();
            String messageBody = StreamUtils.copyToString(inputStream, StandardCharsets.UTF_8);

            UserLoginRequest userLoginRequest = objectMapper.readValue(messageBody, UserLoginRequest.class);

            String username = userLoginRequest.email();
            String password = userLoginRequest.password();

            UsernamePasswordAuthenticationToken authRequest =
                    UsernamePasswordAuthenticationToken.unauthenticated(username, password);
            setDetails(request, authRequest);

            Authentication authentication =
                    this.getAuthenticationManager().authenticate(authRequest);

            // API 로그인은 일반 사용자와 관리자 계정을 모두 허용합니다.
            boolean hasAllowedRole = authentication.getAuthorities().stream()
                    .anyMatch(authority ->
                            "ROLE_USER".equals(authority.getAuthority())
                                    || "ROLE_ADMIN".equals(authority.getAuthority())
                    );

            if (!hasAllowedRole) {
                throw new SecurityException("USER 또는 ADMIN 권한의 계정만 로그인할 수 있습니다.");
            }

            return authentication;
        } catch (IOException | JacksonException e) {
            throw new BadCredentialsException(
                    "로그인 요청을 읽을 수 없습니다.", e
            );
        }

    }

    protected void setDetails(HttpServletRequest request, UsernamePasswordAuthenticationToken authRequest) {
        authRequest.setDetails(this.authenticationDetailsSource.buildDetails(request));
    }

}
