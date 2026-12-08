package com.orinan.api.external.threads.client;

import com.orinan.api.common.exception.ApiException;
import com.orinan.api.external.threads.error.ThreadsApiErrorCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Base64;

@Component
public class ThreadsSignedRequest {

    private final JsonMapper json;
    private final String appSecret;

    public ThreadsSignedRequest(JsonMapper json, @Value("${metamon.threads.app-secret}") String appSecret) {
        this.json = json;
        this.appSecret = appSecret;
    }

    public Event verify(String signedRequest) {
        if (appSecret.isBlank()) throw new ApiException(ThreadsApiErrorCode.NOT_CONFIGURED);
        var parts = signedRequest.split("\\.", -1);
        if (parts.length != 2 || parts[0].isEmpty() || parts[1].isEmpty()) throw invalid();

        try {
            var decoder = Base64.getUrlDecoder();
            var mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(appSecret.getBytes(StandardCharsets.UTF_8), mac.getAlgorithm()));
            var expected = mac.doFinal(parts[1].getBytes(StandardCharsets.US_ASCII));
            if (!MessageDigest.isEqual(expected, decoder.decode(parts[0]))) throw invalid();

            var payload = json.readTree(decoder.decode(parts[1]));
            var accountId = payload.path("user_id").asString();
            var issuedAt = payload.path("issued_at").asLong(0);
            if (!"HMAC-SHA256".equals(payload.path("algorithm").asString()) || !accountId.matches("[0-9]{1,40}")
                    || issuedAt <= 0 || issuedAt > Instant.now().plusSeconds(300).getEpochSecond()) {
                throw invalid();
            }
            return new Event(accountId, LocalDateTime.ofEpochSecond(issuedAt, 0, ZoneOffset.UTC));
        } catch (GeneralSecurityException | IllegalArgumentException | JacksonException exception) {
            throw invalid();
        }
    }

    private ApiException invalid() {
        return new ApiException(ThreadsApiErrorCode.INVALID_SIGNED_REQUEST);
    }

    public record Event(String accountId, LocalDateTime issuedAt) {
    }
}
