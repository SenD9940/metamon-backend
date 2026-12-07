package com.orinan.api.filter.jwt;

import com.orinan.api.common.security.error.SecurityErrorCode;
import com.orinan.api.common.security.writer.SecurityResponseWriter;
import com.orinan.api.domain.token.provider.TokenProvider;
import com.orinan.api.domain.user.service.UserService;
import com.orinan.db.crypto.SearchHashEncoder;
import com.orinan.db.user.enums.UserStatus;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.MalformedJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

// ErrorCode는 프로젝트의 실제 오류 코드 enum을 import하세요.

@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final TokenProvider tokenProvider;
    private final SecurityResponseWriter securityResponseWriter;
    private final UserService userService;
    private final SearchHashEncoder searchHashEncoder;

    // 공개 API와 Swagger 문서는 JWT 없이 조회할 수 있습니다.
    private static final RequestMatcher PUBLIC_PATHS = new OrRequestMatcher(
            // Meta 콜백은 브라우저를 돌려보내며 실제 토큰 교환에는 로그인과 일회용 state가 필요합니다.
            PathPatternRequestMatcher.withDefaults().matcher("/api/oauth/facebook/callback"),
            PathPatternRequestMatcher.withDefaults().matcher("/open-api/**"),
            PathPatternRequestMatcher.withDefaults().matcher("/swagger-ui.html"),
            PathPatternRequestMatcher.withDefaults().matcher("/swagger-ui/**"),
            PathPatternRequestMatcher.withDefaults().matcher("/v3/api-docs"),
            PathPatternRequestMatcher.withDefaults().matcher("/v3/api-docs/**"),
            PathPatternRequestMatcher.withDefaults().matcher("/v3/api-docs.yaml")
    );

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return PUBLIC_PATHS.matches(request);
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authorization = request.getHeader("Authorization");

        // 토큰이 없으면 다음 필터에서 접근 권한 판단
        if (authorization == null) {
            filterChain.doFilter(request, response);
            return;
        }

        if (!authorization.startsWith("Bearer ")) {
            writeUnauthorized(response, SecurityErrorCode.UNAUTHORIZED, "유효하지 않은 인증 헤더입니다.");
            return;
        }

        String accessToken = authorization.substring(7);

        if (accessToken.isBlank()) {
            writeUnauthorized(response, SecurityErrorCode.UNAUTHORIZED, "토큰이 비어 있습니다.");
            return;
        }

        try {
            // getClaims 내부에서 서명 및 만료 검증 수행
            Claims claims = tokenProvider.getClaims(accessToken);

            String username = claims.getSubject();
            String role = claims.get("role", String.class);
            String tokenType = claims.get("tokenType", String.class);

            if (!"ACCESS".equals(tokenType)
                    || username == null || username.isBlank()
                    || role == null || role.isBlank()) {

                throw new MalformedJwtException(
                        "필수 클레임이 유효하지 않습니다."
                );
            }

            var user = userService.findByEmailSearchHash(searchHashEncoder.encode(username)).orElse(null);
            if (user == null || user.getStatus() != UserStatus.REGISTERED) {
                writeUnauthorized(response, SecurityErrorCode.UNAUTHORIZED, "사용할 수 없는 계정입니다.");
                return;
            }
            String authority = "ROLE_" + user.getRole().name();
            if (!authority.equals(role) && !user.getRole().name().equals(role)) {
                writeUnauthorized(response, SecurityErrorCode.UNAUTHORIZED, "계정 권한이 변경되었습니다. 다시 로그인해 주세요.");
                return;
            }

            var authentication =
                    new UsernamePasswordAuthenticationToken(
                            username,
                            null,
                            List.of(new SimpleGrantedAuthority(authority))
                    );

            var context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);

        } catch (ExpiredJwtException e) {
            // 상세 설명뿐 아니라 result_message에도 토큰 만료 문구를 전달합니다.
            writeUnauthorized(response, SecurityErrorCode.TOKEN_EXPIRED, SecurityErrorCode.TOKEN_EXPIRED.getDescription());
            return;

        } catch (JwtException | IllegalArgumentException e) {
            writeUnauthorized(response, SecurityErrorCode.UNAUTHORIZED, "유효하지 않은 토큰입니다.");
            return;
        }

        // 이후 API 오류를 JWT 오류로 잡지 않도록 try-catch 밖에서 실행
        filterChain.doFilter(request, response);
    }



    private void writeUnauthorized(
            HttpServletResponse response,
            SecurityErrorCode errorCode,
            String description
    ) throws IOException {

        SecurityContextHolder.clearContext();

        securityResponseWriter.writeError(
                response,
                HttpServletResponse.SC_UNAUTHORIZED,
                errorCode,
                description
        );
    }
}
