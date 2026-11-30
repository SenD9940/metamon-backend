package com.orinan.api.config.security;

import com.orinan.api.common.security.writer.SecurityResponseWriter;
import com.orinan.api.domain.token.provider.TokenProvider;
import com.orinan.api.filter.jwt.JwtFilter;
import com.orinan.api.filter.login.LoginFilter;
import com.orinan.api.login.LoginFailureHandler;
import com.orinan.api.login.LoginSuccessHandler;
import jakarta.servlet.DispatcherType;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;


@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JsonMapper jsonMapper;
    private final LoginSuccessHandler loginSuccessHandler;
    private final LoginFailureHandler loginFailureHandler;
    private final AuthenticationConfiguration authenticationConfiguration;
    private final TokenProvider tokenProvider;
    private final SecurityResponseWriter securityResponseWriter;

    @Value("${frontend.domain}")
    private String metaFrontendReturnUri;

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(UserDetailsService userDetailsService,
                                                           PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        // 사용자 없음 예외를 비밀번호 불일치 예외로 바꾸지 않고 실패 핸들러에 전달합니다.
        provider.setHideUserNotFoundExceptions(false);
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration
    ) {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        // 주소 전체와 도메인만 입력한 설정을 모두 허용하고 출처 부분만 사용합니다.
        if (metaFrontendReturnUri != null && !metaFrontendReturnUri.isBlank()) {
            String frontendUrl = metaFrontendReturnUri.contains("://")
                    ? metaFrontendReturnUri : "https://" + metaFrontendReturnUri;
            URI frontend = URI.create(frontendUrl);
            if (frontend.getHost() != null) {
                config.addAllowedOrigin(frontend.getScheme() + "://" + frontend.getRawAuthority());
            }
        }
        config.addAllowedMethod("*");
        config.addAllowedHeader("*");
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);

        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http){
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .formLogin(login -> login.disable())
                .authorizeHttpRequests(auth -> auth
                        // 오류 응답을 만드는 내부 요청은 허용해 400/404/500이 403으로 바뀌지 않게 합니다.
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        // Swagger 화면, 정적 파일과 API 명세는 로그인 없이 조회합니다.
                        .requestMatchers("/open-api/**", "/swagger-ui.html", "/swagger-ui/**",
                                "/crawler-account-login.html", "/crawler-account-login.js", "/crawler-account-login.css",
                                "/v3/api-docs", "/v3/api-docs/**", "/v3/api-docs.yaml", "/api/oauth/facebook/callback")
                        .permitAll()
                        .anyRequest().hasAnyRole("USER", "ADMIN")
                )
                .addFilterBefore(new LoginFilter(authenticationManager(authenticationConfiguration), jsonMapper, loginSuccessHandler, loginFailureHandler), UsernamePasswordAuthenticationFilter.class)
                .addFilterAfter(new JwtFilter(tokenProvider, securityResponseWriter), SecurityContextHolderFilter.class)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                );

        return http.build();
    }
}
