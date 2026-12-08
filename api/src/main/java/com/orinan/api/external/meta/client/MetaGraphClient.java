package com.orinan.api.external.meta.client;

import com.orinan.api.common.exception.ApiException;
import com.orinan.api.external.meta.error.MetaErrorCode;
import com.orinan.api.external.meta.model.MetaGraphModels.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriComponentsBuilder;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import java.util.Base64;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Component
public class MetaGraphClient {

    public enum AdEdge {
        CAMPAIGN("campaigns", "id,name,effective_status,created_time"),
        AD_SET("adsets", "id,name,effective_status,created_time,campaign_id"),
        AD("ads", "id,name,effective_status,created_time,adset_id");

        private final String path;
        private final String fields;

        AdEdge(String path, String fields) {
            this.path = path;
            this.fields = fields;
        }
    }

    private static final JsonMapper FORM_JSON = JsonMapper.builder().build();

    private final RestClient graph;
    private final String appId;
    private final String appSecret;
    private final String loginConfigId;
    private final String redirectUri;
    private final String version;

    public MetaGraphClient(@Qualifier("metaRestClient") RestClient graph,
                           @Value("${metamon.meta.app-id}") String appId,
                           @Value("${metamon.meta.app-secret}") String appSecret,
                           @Value("${metamon.meta.login-config-id}") String loginConfigId,
                           @Value("${metamon.meta.redirect-uri}") String redirectUri,
                           @Value("${metamon.meta.graph-version}") String version) {
        this.graph = graph;
        this.appId = appId;
        this.appSecret = appSecret;
        this.loginConfigId = loginConfigId;
        this.redirectUri = redirectUri;
        var configuredVersion = version.trim();
        this.version = configuredVersion.startsWith("v") ? configuredVersion : "v" + configuredVersion;
    }

    public URI authorizationUri(String state) {
        requireConfig();
        var params = new LinkedHashMap<>(Map.of(
                "client_id", appId, "response_type", "code", "redirect_uri", redirectUri, "state", state
        ));
        if (loginConfigId.isBlank()) {
            params.put("scope", "ads_read,ads_management,pages_show_list,pages_read_engagement");
            params.put("auth_type", "rerequest");
        } else {
            params.put("config_id", loginConfigId);
        }
        var uri = UriComponentsBuilder.fromUriString("https://www.facebook.com").pathSegment(version, "dialog", "oauth");
        params.forEach((key, value) -> uri.queryParam(key, "{" + key + "}"));
        return uri.encode().buildAndExpand(params).toUri();
    }

    public Token exchangeCode(String code) {
        requireConfig();
        var shortLived = token(exchangeRequest(Map.of("client_id", appId, "client_secret", appSecret,
                "redirect_uri", redirectUri, "code", code)));
        return token(exchangeRequest(Map.of("client_id", appId, "client_secret", appSecret,
                "grant_type", "fb_exchange_token", "fb_exchange_token", shortLived.accessToken())));
    }

    public Page<Account> accounts(String token, String after) {
        return get(token, pageParams("id,name,currency", after), new ParameterizedTypeReference<Page<Account>>() {}, "me", "adaccounts");
    }

    public Page<Ad> ads(String token, String accountId, AdEdge edge, String after) {
        return get(token, pageParams(edge.fields, after), new ParameterizedTypeReference<Page<Ad>>() {}, accountId, edge.path);
    }

    public Page<Insight> spend(String token, String accountId) {
        return get(token, Map.of("fields", "spend,account_currency", "date_preset", "last_30d", "level", "account"),
                new ParameterizedTypeReference<Page<Insight>>() {}, accountId, "insights");
    }

    public boolean canManageAds(String token) {
        var permissions = get(token, Map.of("limit", "100"), new ParameterizedTypeReference<Page<Permission>>() {}, "me", "permissions");
        return permissions.items().stream().anyMatch(permission ->
                "ads_management".equals(permission.permission()) && "granted".equals(permission.status()));
    }

    public Page<AdvertisingPage> managedPages(String token, String after) {
        return get(token, pageParams("id,name,tasks", after), new ParameterizedTypeReference<Page<AdvertisingPage>>() {}, "me", "accounts");
    }

    public Page<Performance> performance(String token, String adId) {
        return get(token, Map.of("fields", "impressions,inline_link_clicks,spend", "date_preset", "last_7d"),
                new ParameterizedTypeReference<Page<Performance>>() {}, adId, "insights");
    }

    public AdDetails adDetails(String token, String adId) {
        String fields = "id,account_id,name,configured_status,creative{id,object_story_id,object_story_spec,asset_feed_spec,product_set_id,url_tags}";
        return get(token, Map.of("fields", fields), new ParameterizedTypeReference<AdDetails>() {}, adId);
    }

    public AdDelivery delivery(String token, String adId) {
        return get(token, Map.of("fields", "account_id,configured_status,effective_status,name"),
                new ParameterizedTypeReference<AdDelivery>() {}, adId);
    }

    public String createPausedCampaign(String token, String accountId, String name) {
        return createdId(post(token, Map.of("name", name, "objective", "OUTCOME_TRAFFIC", "status", "PAUSED",
                "buying_type", "AUCTION", "special_ad_categories", "[]", "is_adset_budget_sharing_enabled", "false"),
                accountId, "campaigns"));
    }

    public String createPausedAdSet(String token, String accountId, String campaignId, String name, long budget,
                                    String country, String optimization, String placement) {
        var targeting = new LinkedHashMap<String, Object>();
        targeting.put("geo_locations", Map.of("countries", List.of(country)));
        if ("FACEBOOK_FEED".equals(placement)) {
            targeting.put("publisher_platforms", List.of("facebook"));
            targeting.put("facebook_positions", List.of("feed"));
        }
        return createdId(post(token, Map.of(
                "name", name, "campaign_id", campaignId, "daily_budget", Long.toString(budget),
                "destination_type", "WEBSITE", "billing_event", "IMPRESSIONS", "optimization_goal", optimization,
                "bid_strategy", "LOWEST_COST_WITHOUT_CAP", "targeting", FORM_JSON.writeValueAsString(targeting), "status", "PAUSED"
        ), accountId, "adsets"));
    }

    public String uploadImage(String token, String accountId, byte[] image) {
        var result = post(token, Map.of("bytes", Base64.getEncoder().encodeToString(image)), accountId, "adimages");
        for (var item : result.path("images")) {
            var hash = item.path("hash").asString("");
            if (!hash.isBlank()) return hash;
        }
        throw new ApiException(MetaErrorCode.UPSTREAM_FAILURE);
    }

    public String createCreative(String token, String accountId, String pageId, String name, String headline,
                                 String message, String url, String callToAction, String imageHash) {
        var linkData = Map.of("image_hash", imageHash, "link", url, "name", headline, "message", message,
                "call_to_action", Map.of("type", callToAction, "value", Map.of("link", url)));
        var story = FORM_JSON.writeValueAsString(Map.of("page_id", pageId, "link_data", linkData));
        return createdId(post(token, Map.of("name", name, "object_story_spec", story), accountId, "adcreatives"));
    }

    public String createPausedAd(String token, String accountId, String name, String adSetId, String creativeId) {
        return createdId(post(token, Map.of("name", name, "adset_id", adSetId, "status", "PAUSED",
                "creative", FORM_JSON.writeValueAsString(Map.of("creative_id", creativeId))), accountId, "ads"));
    }

    public String createCreativeFromStory(String token, String accountId, String name, JsonNode story, String urlTags) {
        var fields = new LinkedHashMap<>(Map.of("name", name, "object_story_spec", FORM_JSON.writeValueAsString(story)));
        if (urlTags != null && !urlTags.isBlank()) fields.put("url_tags", urlTags);
        return createdId(post(token, fields, accountId, "adcreatives"));
    }

    public void editAd(String token, String id, String name, String status, String creativeId) {
        var fields = new LinkedHashMap<String, String>();
        if (name != null) fields.put("name", name);
        if (status != null) fields.put("status", status);
        if (creativeId != null) fields.put("creative", FORM_JSON.writeValueAsString(Map.of("creative_id", creativeId)));
        if (!fields.isEmpty()) update(token, id, fields);
    }

    public void setActive(String token, String id, boolean active) {
        update(token, id, Map.of("status", active ? "ACTIVE" : "PAUSED"));
    }

    private void update(String token, String id, Map<String, String> fields) {
        var result = post(token, fields, id);
        if (!result.path("success").asBoolean(false)) throw new ApiException(MetaErrorCode.UPSTREAM_FAILURE);
    }

    private String createdId(JsonNode result) {
        var id = result.path("id").asString("");
        if (!id.matches("[0-9]{1,32}")) throw new ApiException(MetaErrorCode.UPSTREAM_FAILURE);
        return id;
    }

    private JsonNode post(String token, Map<String, String> params, String... path) {
        requireConfig();
        var form = new LinkedMultiValueMap<String, String>();
        params.forEach(form::add);
        form.add("appsecret_proof", proof(token));
        try {
            var result = graph.post().uri(uri -> uri.pathSegment(version).pathSegment(path).build())
                    .headers(headers -> headers.setBearerAuth(token))
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form).retrieve().body(JsonNode.class);
            if (result == null) throw new ApiException(MetaErrorCode.UPSTREAM_FAILURE);
            return result;
        } catch (RestClientResponseException exception) {
            var failure = error(exception, false);
            throw new ApiException(failure == MetaErrorCode.UPSTREAM_FAILURE && exception.getStatusCode().is4xxClientError()
                    ? MetaErrorCode.PUBLISH_REJECTED : failure);
        } catch (RestClientException exception) {
            throw new ApiException(MetaErrorCode.UPSTREAM_FAILURE);
        }
    }

    private Map<String, String> pageParams(String fields, String after) {
        var params = new LinkedHashMap<>(Map.of("fields", fields, "limit", "100"));
        if (after != null && !after.isBlank()) params.put("after", after);
        return params;
    }

    private RestClient.RequestHeadersSpec<?> exchangeRequest(Map<String, String> params) {
        return request(params, "oauth", "access_token");
    }

    private Token token(RestClient.RequestHeadersSpec<?> request) {
        try {
            var result = request.retrieve().body(Token.class);
            if (result == null || result.accessToken() == null || result.accessToken().isBlank()) {
                throw new ApiException(MetaErrorCode.AUTHORIZATION_FAILED);
            }
            return result;
        } catch (RestClientResponseException exception) {
            throw new ApiException(error(exception, true));
        } catch (RestClientException exception) {
            throw new ApiException(MetaErrorCode.UPSTREAM_FAILURE);
        }
    }

    private <T> T get(String token, Map<String, String> params, ParameterizedTypeReference<T> type, String... path) {
        requireConfig();
        var secureParams = new LinkedHashMap<>(params);
        secureParams.put("appsecret_proof", proof(token));
        try {
            var result = request(secureParams, path).headers(headers -> headers.setBearerAuth(token)).retrieve().body(type);
            if (result == null) throw new ApiException(MetaErrorCode.UPSTREAM_FAILURE);
            return result;
        } catch (RestClientResponseException exception) {
            throw new ApiException(error(exception, false));
        } catch (RestClientException exception) {
            throw new ApiException(MetaErrorCode.UPSTREAM_FAILURE);
        }
    }

    private RestClient.RequestHeadersSpec<?> request(Map<String, String> params, String... path) {
        return graph.get().uri(uri -> {
            uri.pathSegment(version).pathSegment(path);
            params.forEach((key, value) -> uri.queryParam(key, "{" + key + "}"));
            return uri.build(params);
        });
    }

    private void requireConfig() {
        if (appId.isBlank() || appSecret.isBlank() || redirectUri.isBlank() || !version.matches("v[0-9]+\\.[0-9]+")) {
            throw new ApiException(MetaErrorCode.NOT_CONFIGURED);
        }
    }

    private String proof(String token) {
        try {
            var mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(appSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(token.getBytes(StandardCharsets.UTF_8)));
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Meta app secret proof could not be computed");
        }
    }

    private MetaErrorCode error(RestClientResponseException exception, boolean exchange) {
        GraphError details = null;
        try {
            var envelope = exception.getResponseBodyAs(ErrorEnvelope.class);
            if (envelope != null) details = envelope.error();
        } catch (RuntimeException ignored) {
            // Provider response bodies may use different formats.
        }
        int code = details == null ? 0 : details.code();
        int status = exception.getStatusCode().value();
        log.warn("Meta Graph request failed: status={}, code={}, trace={}", status, code, details == null ? null : details.fbtraceId());
        if (status == 429 || code == 4 || code == 17 || code == 32 || code == 613) return MetaErrorCode.RATE_LIMITED;
        if (exchange && status < 500) return MetaErrorCode.AUTHORIZATION_FAILED;
        if (code == 190 || status == 401) return MetaErrorCode.RECONNECT_REQUIRED;
        if (code == 10 || code == 200 || status == 403) return MetaErrorCode.PERMISSION_REQUIRED;
        return MetaErrorCode.UPSTREAM_FAILURE;
    }
}
