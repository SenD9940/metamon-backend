package com.orinan.api.external.threads.client;

import com.orinan.api.common.exception.ApiException;
import com.orinan.api.external.threads.error.ThreadsApiErrorCode;
import com.orinan.api.external.threads.model.ThreadsApiModels.*;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.function.Supplier;

@Component
public class ThreadsApiClient {

    private static final String SCOPES = "threads_basic,threads_content_publish";
    private static final String VERSION = "/v1.0";
    private static final String FIELDS = "id,text,media_type,timestamp,permalink";

    private final RestClient rest;
    private final String appId;
    private final String appSecret;
    private final String redirectUri;

    public ThreadsApiClient(@Qualifier("threadsRestClient") RestClient rest,
                            @Value("${metamon.threads.app-id}") String appId, @Value("${metamon.threads.app-secret}") String appSecret,
                            @Value("${metamon.threads.redirect-uri}") String redirectUri) {
        this.rest = rest;
        this.appId = appId;
        this.appSecret = appSecret;
        this.redirectUri = redirectUri;
    }

    public URI authorizationUri(String state) {
        requireConfigured();
        return UriComponentsBuilder.fromUriString("https://threads.com/oauth/authorize")
                .queryParam("client_id", "{appId}").queryParam("redirect_uri", "{redirectUri}")
                .queryParam("scope", "{scope}").queryParam("response_type", "code").queryParam("state", "{state}")
                .encode().buildAndExpand(appId, redirectUri, SCOPES, state).toUri();
    }

    public ShortToken exchangeCode(String code) {
        requireConfigured();
        var form = new LinkedMultiValueMap<String, String>();
        form.add("client_id", appId);
        form.add("client_secret", appSecret);
        form.add("grant_type", "authorization_code");
        form.add("redirect_uri", redirectUri);
        form.add("code", code);
        var token = request(() -> rest.post().uri("/oauth/access_token").contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .accept(MediaType.APPLICATION_JSON).body(form).retrieve().body(ShortToken.class));
        if (blank(token.accessToken()) || blank(token.userId())) throw new ApiException(ThreadsApiErrorCode.UNAVAILABLE);
        return token;
    }

    public Token longLivedToken(String token) {
        requireConfigured();
        return token(request(() -> rest.get().uri("/access_token?grant_type=th_exchange_token&client_secret={secret}&access_token={token}",
                appSecret, token).accept(MediaType.APPLICATION_JSON).retrieve().body(Token.class)));
    }

    public Token refresh(String token) {
        return token(request(() -> rest.get().uri("/refresh_access_token?grant_type=th_refresh_token&access_token={token}", token)
                .accept(MediaType.APPLICATION_JSON).retrieve().body(Token.class)));
    }

    public Profile profile(String token) {
        return request(() -> rest.get().uri(VERSION + "/me?fields=id,username")
                .headers(headers -> headers.setBearerAuth(token)).accept(MediaType.APPLICATION_JSON).retrieve().body(Profile.class));
    }

    public PostPage posts(String token, String userId, String after, int limit) {
        return request(() -> rest.get().uri(builder -> {
                    builder.path(VERSION + "/{userId}/threads").queryParam("fields", FIELDS).queryParam("limit", limit);
                    if (after != null) return builder.queryParam("after", "{after}").build(userId, after);
                    return builder.build(userId);
                }).headers(headers -> headers.setBearerAuth(token)).accept(MediaType.APPLICATION_JSON).retrieve().body(PostPage.class));
    }

    public String createText(String token, String userId, String text) {
        var form = new LinkedMultiValueMap<String, String>();
        form.add("media_type", "TEXT");
        form.add("text", text);
        form.add("access_token", token);
        return id(request(() -> rest.post().uri(VERSION + "/{userId}/threads", userId)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED).body(form).retrieve().body(Published.class)));
    }

    public String publish(String token, String userId, String container) {
        var form = new LinkedMultiValueMap<String, String>();
        form.add("creation_id", container);
        form.add("access_token", token);
        try {
            return id(request(() -> rest.post().uri(VERSION + "/{userId}/threads_publish", userId)
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED).body(form).retrieve().body(Published.class)));
        } catch (ApiException exception) {
            if (exception.getCodeIfs() == ThreadsApiErrorCode.UNAVAILABLE) {
                throw new ApiException(ThreadsApiErrorCode.PUBLISH_UNCERTAIN);
            }
            throw exception;
        }
    }

    private <T> T request(Supplier<T> action) {
        try {
            var result = action.get();
            if (result == null) throw new ApiException(ThreadsApiErrorCode.UNAVAILABLE);
            return result;
        } catch (RestClientResponseException exception) {
            throw new ApiException(errorFor(exception));
        } catch (RestClientException exception) {
            throw new ApiException(ThreadsApiErrorCode.UNAVAILABLE);
        }
    }

    private ThreadsApiErrorCode errorFor(RestClientResponseException exception) {
        Integer providerCode = null;
        try {
            var response = exception.getResponseBodyAs(ErrorResponse.class);
            if (response != null && response.error() != null) providerCode = response.error().code();
        } catch (RestClientException | IllegalStateException ignored) {
            // A gateway can return a plain-text status instead of a Graph error.
        }
        if (providerCode != null) {
            switch (providerCode) {
                case 190, 102 -> { return ThreadsApiErrorCode.RECONNECT_REQUIRED; }
                case 10, 200 -> { return ThreadsApiErrorCode.PERMISSION_REQUIRED; }
                case 4, 17, 32, 613 -> { return ThreadsApiErrorCode.RATE_LIMITED; }
                default -> { }
            }
        }
        return switch (exception.getStatusCode().value()) {
            case 400, 422 -> ThreadsApiErrorCode.REQUEST_REJECTED;
            case 401 -> ThreadsApiErrorCode.RECONNECT_REQUIRED;
            case 403 -> ThreadsApiErrorCode.PERMISSION_REQUIRED;
            case 429 -> ThreadsApiErrorCode.RATE_LIMITED;
            default -> ThreadsApiErrorCode.UNAVAILABLE;
        };
    }

    private Token token(Token token) {
        if (blank(token.accessToken()) || token.expiresIn() == null || token.expiresIn() <= 0) {
            throw new ApiException(ThreadsApiErrorCode.UNAVAILABLE);
        }
        return token;
    }

    private String id(Published result) {
        if (blank(result.id())) throw new ApiException(ThreadsApiErrorCode.UNAVAILABLE);
        return result.id();
    }

    private void requireConfigured() {
        if (blank(appId) || blank(appSecret) || blank(redirectUri)) throw new ApiException(ThreadsApiErrorCode.NOT_CONFIGURED);
    }

    private boolean blank(String value) {
        return value == null || value.isBlank();
    }
}
