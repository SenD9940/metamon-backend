package com.orinan.api.external.meta;

import com.orinan.api.external.meta.client.MetaGraphClient;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class MetaGraphClientTest {

    @Test
    void buildsOAuthUrlAndExchangesCodeWithoutSharingTokensWithBrowser() {
        var mapper = JsonMapper.builder().propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE).build();
        var builder = RestClient.builder().baseUrl("https://graph.facebook.com")
                .configureMessageConverters(converters -> converters.registerDefaults()
                        .withJsonConverter(new JacksonJsonHttpMessageConverter(mapper)));
        var server = MockRestServiceServer.bindTo(builder).build();
        var graph = new MetaGraphClient(builder.build(), "app-id", "app-secret", "login-config",
                "https://backend.example.com/api/oauth/facebook/callback", "27.0");

        assertThat(graph.authorizationUri("state-value").toString())
                .startsWith("https://www.facebook.com/v27.0/dialog/oauth?")
                .contains("state=state-value", "config_id=login-config", "response_type=code")
                .doesNotContain("app-secret");

        server.expect(request -> {
            assertThat(request.getURI().getPath()).isEqualTo("/v27.0/oauth/access_token");
            assertThat(request.getURI().getRawQuery()).contains("code=code%2B%3D");
        }).andRespond(withSuccess("""
                {"access_token":"short-token","expires_in":3600}
                """, MediaType.APPLICATION_JSON));

        server.expect(request -> {
            assertThat(request.getURI().getPath()).isEqualTo("/v27.0/oauth/access_token");
            assertThat(request.getURI().getRawQuery()).contains("grant_type=fb_exchange_token", "fb_exchange_token=short-token");
        }).andRespond(withSuccess("""
                {"access_token":"long-token","expires_in":5184000}
                """, MediaType.APPLICATION_JSON));

        server.expect(request -> {
            assertThat(request.getURI().getHost()).isEqualTo("graph.facebook.com");
            assertThat(request.getURI().getPath()).isEqualTo("/v27.0/me/adaccounts");
            assertThat(request.getURI().getRawQuery()).contains("after=opaque%2B%3D", "appsecret_proof=").doesNotContain("long-token");
        }).andExpect(header("Authorization", "Bearer long-token")).andRespond(withSuccess("""
                {"data":[{"id":"act_123","name":"Ads Account","currency":"USD"}],
                 "paging":{"cursors":{"after":"cursor"},"next":"https://graph.facebook.com/next"}}
                """, MediaType.APPLICATION_JSON));

        var token = graph.exchangeCode("code+=");
        assertThat(token.expiresIn()).isEqualTo(5184000L);
        var page = graph.accounts(token.accessToken(), "opaque+=");
        assertThat(page.items()).singleElement().satisfies(account -> assertThat(account.id()).isEqualTo("act_123"));
        assertThat(page.nextCursor()).isEqualTo("cursor");
        server.verify();
    }

    @Test
    void stagesAdSetWithAccountBudgetAndReadsStringValuedInsights() {
        var mapper = JsonMapper.builder().propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE).build();
        var builder = RestClient.builder().baseUrl("https://graph.facebook.com")
                .configureMessageConverters(converters -> converters.registerDefaults()
                        .withJsonConverter(new JacksonJsonHttpMessageConverter(mapper)));
        var server = MockRestServiceServer.bindTo(builder).build();
        var graph = new MetaGraphClient(builder.build(), "app-id", "app-secret", "",
                "https://backend.example.com/api/oauth/facebook/callback", "27.0");

        server.expect(requestTo("https://graph.facebook.com/v27.0/act_123/adsets"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer test-token"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(content().string(containsString("daily_budget=12500")))
                .andExpect(content().string(containsString("status=PAUSED")))
                .andExpect(content().string(containsString("facebook_positions")))
                .andRespond(withSuccess("""
                        {"id":"202"}
                        """, MediaType.APPLICATION_JSON));
        server.expect(request -> {
            assertThat(request.getURI().getPath()).isEqualTo("/v27.0/301/insights");
            assertThat(request.getURI().getRawQuery()).contains("date_preset=last_7d", "inline_link_clicks");
        }).andRespond(withSuccess("""
                {"data":[{"impressions":"1500","inline_link_clicks":"5","spend":"42.30"}]}
                """, MediaType.APPLICATION_JSON));

        assertThat(graph.createPausedAdSet("test-token", "act_123", "201", "Cup", 12500L,
                "KR", "LINK_CLICKS", "FACEBOOK_FEED")).isEqualTo("202");
        assertThat(graph.performance("test-token", "301").items()).singleElement().satisfies(result -> {
            assertThat(result.impressions()).isEqualTo(1500L);
            assertThat(result.inlineLinkClicks()).isEqualTo(5L);
            assertThat(result.spend()).isEqualByComparingTo(new BigDecimal("42.30"));
        });
        server.verify();
    }
}
