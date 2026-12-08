package com.orinan.api.domain.threads.business;

import com.orinan.api.common.annotation.Business;
import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.platform.controller.model.PlatformResponses;
import com.orinan.api.domain.threads.controller.model.ThreadsModels;
import com.orinan.api.domain.threads.converter.ThreadsConverter;
import com.orinan.api.domain.threads.error.ThreadsConnectionErrorCode;
import com.orinan.api.external.threads.client.ThreadsApiClient;
import com.orinan.api.external.threads.error.ThreadsApiErrorCode;
import com.orinan.db.platform.PlatformConnectionEntity;
import lombok.RequiredArgsConstructor;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
import java.util.regex.Pattern;

@Business
@RequiredArgsConstructor
public class ThreadsBusiness {

    private static final Pattern GRAPHEME = Pattern.compile("\\X");

    private final ThreadsConnectionStore store;
    private final ThreadsApiClient client;
    private final ThreadsConverter converter;

    public ThreadsModels.Authorization start(String email, Long workspaceId) {
        var state = UUID.randomUUID().toString();
        var url = client.authorizationUri(state);
        store.start(email, workspaceId, state);
        return new ThreadsModels.Authorization(url.toString(), state);
    }

    public PlatformResponses.Connection finish(String email, Long workspaceId, ThreadsModels.Exchange request) {
        store.claim(email, workspaceId, request.state());
        var shortToken = client.exchangeCode(request.code());
        var token = client.longLivedToken(shortToken.accessToken());
        var profile = client.profile(token.accessToken());
        if (!shortToken.userId().equals(profile.id()) || !profile.id().matches("[0-9]{1,40}")
                || profile.username() == null || profile.username().isBlank() || profile.username().length() >= 200) {
            throw new ApiException(ThreadsApiErrorCode.PERMISSION_REQUIRED);
        }
        return store.link(email, workspaceId, request.state(), profile, token);
    }

    public ThreadsModels.PostPage posts(String email, Long workspaceId, String after, int size) {
        var account = activeAccount(email, workspaceId);
        return converter.toPosts(client.posts(account.getAccessToken(), account.getExternalAccountId(), after, size), after);
    }

    public ThreadsModels.Published publish(String email, Long workspaceId, String text) {
        var content = text.strip();
        if (length(content) > 500) throw new ApiException(ThreadsConnectionErrorCode.CONTENT_TOO_LONG);
        var account = activeAccount(email, workspaceId);
        var container = client.createText(account.getAccessToken(), account.getExternalAccountId(), content);
        store.verifyBeforePublish(email, workspaceId, account);
        return new ThreadsModels.Published(client.publish(account.getAccessToken(), account.getExternalAccountId(), container));
    }

    public void disconnect(String email, Long workspaceId) {
        store.disconnect(email, workspaceId);
    }

    private PlatformConnectionEntity activeAccount(String email, Long workspaceId) {
        var account = store.session(email, workspaceId);
        if (account.getTokenExpiresAt().isAfter(LocalDateTime.now(ZoneOffset.UTC).plusDays(7))) return account;
        return store.refresh(email, workspaceId, account, client.refresh(account.getAccessToken()));
    }

    private int length(String text) {
        return GRAPHEME.matcher(text).results().mapToInt(result -> {
            var group = result.group();
            var emoji = group.codePoints().anyMatch(cp -> Character.isEmojiPresentation(cp) || cp == 0xfe0f || cp == 0x20e3);
            return emoji ? group.getBytes(StandardCharsets.UTF_8).length : 1;
        }).sum();
    }
}
