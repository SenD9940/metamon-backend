package com.orinan.api.domain.platform.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.nio.charset.StandardCharsets;
import java.net.URLEncoder;

@RestController
public class MetaOAuthCallbackController {

    private final String frontendBaseUrl;

    public MetaOAuthCallbackController(@Value("${frontend.base-url}") String frontendBaseUrl) {
        this.frontendBaseUrl = frontendBaseUrl;
    }

    @GetMapping({"/api/oauth/facebook/callback", "/open-api/v1/meta/callback"})
    public ResponseEntity<Void> callback(@RequestParam(required = false) String state,
                                         @RequestParam(required = false) String code,
                                         @RequestParam(required = false) String error) {
        var validState = state != null && state.matches("[0-9a-fA-F-]{36}") ? state : "";
        var accepted = error == null && code != null && !code.isBlank() && code.length() <= 4096 && !validState.isEmpty();
        var fragment = "state=" + validState + (accepted ? "&code=" + URLEncoder.encode(code, StandardCharsets.UTF_8) : "&error=denied");
        var location = UriComponentsBuilder.fromUriString(frontendBaseUrl).pathSegment("meta", "oauth", "callback")
                .fragment(fragment).build(true).toUri();
        return ResponseEntity.status(HttpStatus.SEE_OTHER).location(location)
                .header("Referrer-Policy", "no-referrer").cacheControl(CacheControl.noStore()).build();
    }
}
