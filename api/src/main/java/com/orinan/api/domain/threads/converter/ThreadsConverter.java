package com.orinan.api.domain.threads.converter;

import com.orinan.api.common.annotation.Converter;
import com.orinan.api.domain.threads.controller.model.ThreadsModels;
import com.orinan.api.external.threads.model.ThreadsApiModels;

import java.net.URI;
import java.util.Locale;
import java.util.Set;

@Converter
public class ThreadsConverter {

    private static final Set<String> PERMALINK_HOSTS = Set.of("threads.com", "www.threads.com", "threads.net", "www.threads.net");

    public ThreadsModels.PostPage toPosts(ThreadsApiModels.PostPage page, String previous) {
        return new ThreadsModels.PostPage(page.items().stream().filter(post -> post.id() != null)
                .map(post -> new ThreadsModels.Post(post.id(), post.text(), post.mediaType(), post.timestamp(),
                        permalink(post.permalink()))).toList(), page.nextCursor(previous));
    }

    private String permalink(String value) {
        if (value == null) return null;
        try {
            var uri = URI.create(value);
            if ("https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null && uri.getUserInfo() == null
                    && uri.getPort() == -1 && PERMALINK_HOSTS.contains(uri.getHost().toLowerCase(Locale.ROOT))) {
                return uri.toASCIIString();
            }
        } catch (IllegalArgumentException ignored) {
            // The list can still show posts whose provider permalink is unavailable.
        }
        return null;
    }
}
