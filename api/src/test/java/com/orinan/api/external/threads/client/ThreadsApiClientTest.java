package com.orinan.api.external.threads.client;

import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.threads.converter.ThreadsConverter;
import com.orinan.api.external.threads.error.ThreadsApiErrorCode;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.http.HttpMethod.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class ThreadsApiClientTest {

    private static final String HOST = "https://graph.threads.com";
    private static final String REDIRECT = "https://www.metamon.ai.kr/api/oauth/threads/callback";

    private final RestClient.Builder builder = RestClient.builder().baseUrl(HOST)
            .configureMessageConverters(converters -> converters.registerDefaults().withJsonConverter(
                    new JacksonJsonHttpMessageConverter(JsonMapper.builder()
                            .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE).build())));
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
    private final ThreadsApiClient client = new ThreadsApiClient(builder.build(), "12345", "fixture-secret", REDIRECT);

    @Test
    void exchangesAndRefreshesTokensWithTheThreadsOAuthParameters() {
        assertThat(client.authorizationUri("test-state").toString()).isEqualTo(
                "https://threads.com/oauth/authorize?client_id=12345&redirect_uri=https%3A%2F%2Fwww.metamon.ai.kr%2Fapi%2Foauth%2Fthreads%2Fcallback"
                        + "&scope=threads_basic%2Cthreads_content_publish&response_type=code&state=test-state");

        server.expect(requestTo(HOST + "/oauth/access_token")).andExpect(method(POST))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(content().string(containsString("client_secret=fixture-secret")))
                .andExpect(content().string(containsString("redirect_uri=https%3A%2F%2Fwww.metamon.ai.kr%2Fapi%2Foauth%2Fthreads%2Fcallback")))
                .andExpect(content().string(containsString("code=one%2Btime")))
                .andRespond(withSuccess("""
                        {"access_token":"short","user_id":111}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(HOST + "/access_token?grant_type=th_exchange_token&client_secret=fixture-secret&access_token=short"))
                .andRespond(withSuccess("""
                        {"access_token":"long","expires_in":5184000}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(HOST + "/refresh_access_token?grant_type=th_refresh_token&access_token=long"))
                .andRespond(withSuccess("""
                        {"access_token":"renewed","expires_in":5184000}
                        """, MediaType.APPLICATION_JSON));

        var temporary = client.exchangeCode("one+time");
        assertThat(temporary.userId()).isEqualTo("111");
        var token = client.longLivedToken(temporary.accessToken());
        assertThat(client.refresh(token.accessToken()).accessToken()).isEqualTo("renewed");
        server.verify();
    }

    @Test
    void readsOwnPostsAndKeepsTheOpaqueCursorWithoutFollowingProviderLinks() {
        server.expect(requestTo(org.hamcrest.Matchers.startsWith(HOST + "/v1.0/111/threads?")))
                .andExpect(method(GET)).andExpect(header("Authorization", "Bearer long"))
                .andExpect(queryParam("limit", "25")).andExpect(requestTo(containsString("after=opaque%2B%3D")))
                .andRespond(withSuccess("""
                        {"data":[{"id":"777","text":"테스트 글","media_type":"TEXT_POST",
                          "timestamp":"2026-12-06T09:00:00+0000","permalink":"https://www.threads.com/@store/post/abc"},
                          {"id":"778","permalink":"https://untrusted.example/post"}],
                         "paging":{"next":"https://graph.threads.com/next?access_token=secret","cursors":{"after":"next+="}}}
                        """, MediaType.APPLICATION_JSON));

        var page = new ThreadsConverter().toPosts(client.posts("long", "111", "opaque+=", 25), "opaque+=");
        assertThat(page.nextCursor()).isEqualTo("next+=");
        assertThat(page.posts().getFirst().permalink()).startsWith("https://www.threads.com/");
        assertThat(page.posts().getLast().permalink()).isNull();
        assertThat(page.toString()).doesNotContain("access_token");
        server.verify();
    }

    @Test
    void publishesTheTextContainerAndDoesNotRetryAnUncertainPublish() {
        server.expect(requestTo(HOST + "/v1.0/111/threads")).andExpect(method(POST))
                .andExpect(content().string(containsString("media_type=TEXT")))
                .andExpect(content().string(containsString("text=A%26B+%2B+C")))
                .andRespond(withSuccess("{\"id\":\"12300\"}", MediaType.APPLICATION_JSON));
        server.expect(requestTo(HOST + "/v1.0/111/threads_publish")).andExpect(method(POST))
                .andExpect(content().string(containsString("creation_id=12300")))
                .andRespond(withStatus(HttpStatus.BAD_GATEWAY));

        String container = client.createText("long", "111", "A&B + C");
        assertThatThrownBy(() -> client.publish("long", "111", container))
                .isInstanceOfSatisfying(ApiException.class, error ->
                        assertThat(error.getCodeIfs()).isEqualTo(ThreadsApiErrorCode.PUBLISH_UNCERTAIN));
        server.verify();
    }
}
