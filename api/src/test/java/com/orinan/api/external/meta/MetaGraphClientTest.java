package com.orinan.api.external.meta;

import com.orinan.api.external.meta.client.MetaGraphClient;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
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
}
