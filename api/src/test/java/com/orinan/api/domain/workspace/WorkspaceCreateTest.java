package com.orinan.api.domain.workspace;

import com.orinan.api.common.exception.ApiException;
import com.orinan.api.external.threads.client.ThreadsApiClient;
import com.orinan.api.external.threads.model.ThreadsApiModels;
import com.orinan.api.external.naver.client.NaverCommerceClient;
import com.orinan.api.external.naver.error.NaverCommerceErrorCode;
import com.orinan.api.external.naver.model.NaverCommerceModels;
import com.orinan.api.external.openai.client.OpenAiImageClient;
import com.orinan.api.external.meta.client.MetaGraphClient;
import com.orinan.api.external.meta.model.MetaGraphModels;
import com.orinan.api.external.openai.client.OpenAiAdPlanner;
import com.orinan.api.domain.metaad.business.MetaAdAutomationBusiness;
import com.orinan.api.domain.metaad.scheduler.MetaAdAutomationScheduler;
import com.orinan.db.metaad.MetaAdDeploymentRepository;
import com.orinan.db.platform.Platform;
import com.orinan.db.platform.PlatformConnectionEntity;
import com.orinan.db.platform.PlatformConnectionRepository;
import com.orinan.db.platform.PlatformRecordEntity;
import com.orinan.db.platform.PlatformRecordRepository;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;
import com.orinan.db.user.UserRepository;
import com.orinan.db.user.enums.UserRole;
import com.orinan.db.worksapce.WorkspaceRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.matches;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:workspace_flow;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.batch.job.enabled=false",
        "spring.mail.host=127.0.0.1",
        "spring.mail.port=1",
        "spring.mail.username=test@example.com",
        "frontend.base-url=http://localhost:8700",
        "metamon.threads.app-secret=threads-test-secret",
        "aes.key.personal-data-key=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=",
        "aes.key.search-hmac-key=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=",
        "token.secret.key=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=",
        "token.access-token.plus-hour=1",
        "token.refresh-token.plus-hour=24"
})
@ActiveProfiles("test")
@AutoConfigureMockMvc
class WorkspaceCreateTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    JsonMapper mapper;

    @Autowired
    UserRepository userRepository;

    @Autowired
    WorkspaceRepository workspaceRepository;

    @Autowired
    PlatformConnectionRepository connections;

    @Autowired
    PlatformRecordRepository records;

    @Autowired
    JdbcTemplate jdbc;

    @MockitoBean
    NaverCommerceClient naverClient;

    @MockitoBean
    ThreadsApiClient threadsClient;

    @MockitoBean
    OpenAiImageClient openAiImageClient;

    @MockitoBean
    MetaGraphClient metaGraphClient;

    @MockitoBean
    OpenAiAdPlanner adPlanner;

    @MockitoBean
    MetaAdAutomationScheduler automationScheduler;

    @Autowired
    MetaAdAutomationBusiness automation;

    @Autowired
    MetaAdDeploymentRepository adDeployments;

    @Test
    void workspaceFeaturesWorkWithoutPaymentAndEnforceMembership() throws Exception {
        register("owner@example.com");
        register("outsider@example.com");
        var owner = login("owner@example.com");
        var outsider = login("outsider@example.com");

        var workspace = body(json(post("/api/workspaces/register"), owner, """
                {"name":"테스트 워크스페이스"}
                """).andExpect(status().isOk())
                .andExpect(jsonPath("$.body.role").value("MASTER"))
                .andExpect(jsonPath("$.body.status").value("REGISTERED")));
        long id = workspace.path("id").asLong();
        var path = "/api/workspaces/" + id;
        json(get(path), outsider, null).andExpect(status().isForbidden());
        json(get("/api/workspaces"), owner, null).andExpect(jsonPath("$.body[0].id").value(id));
        json(post(path + "/payments/test"), owner, """
                {"method":"CARD"}
                """).andExpect(status().isNotFound());
        json(put(path + "/platforms/META/connection"), owner, """
                {"account":"마케팅팀"}
                """).andExpect(status().isOk());
        long campaign = body(json(post(path + "/platforms/meta/campaigns"), owner, """
                {"name":"신제품","objective":"SALES"}
                """).andExpect(status().isOk())).path("id").asLong();
        long adSet = body(json(post(path + "/platforms/meta/ad-sets"), owner, """
                {"name":"신규 방문자","campaign_id":%d,"daily_budget":10000,"placement":"FEED"}
                """.formatted(campaign)).andExpect(status().isOk())).path("id").asLong();
        json(post(path + "/platforms/meta/ads"), owner, """
                {"name":"신제품 광고","ad_set_id":%d,"headline":"신제품","content":"지금 만나 보세요"}
                """.formatted(adSet)).andExpect(status().isOk());
        json(get(path + "/platforms/META/records?kind=AD"), owner, null)
                .andExpect(jsonPath("$.body.total_items").value(1))
                .andExpect(jsonPath("$.body.content[0].parent_id").value(adSet));
        json(get(path + "/platforms/totals"), owner, null).andExpect(status().isOk());

        long otherId = body(json(post("/api/workspaces/register"), outsider, """
                {"name":"별도 워크스페이스"}
                """).andExpect(status().isOk())).path("id").asLong();
        var otherPath = "/api/workspaces/" + otherId;
        var expiredWorkspace = workspaceRepository.findById(otherId).orElseThrow();
        expiredWorkspace.setPassExpiresAt(LocalDateTime.now().minusDays(1));
        workspaceRepository.save(expiredWorkspace);
        json(put(otherPath + "/platforms/META/connection"), outsider, """
                {"account":"별도 계정"}
                """).andExpect(status().isOk());
        json(post(otherPath + "/platforms/meta/ad-sets"), outsider, """
                {"name":"다른 팀 캠페인","campaign_id":%d,"daily_budget":10000,"placement":"FEED"}
                """.formatted(campaign)).andExpect(status().isBadRequest());

        long invite = body(json(post("/api/workspace-invitations"), owner, """
                {"workspace_id":%d,"email":"outsider@example.com"}
                """.formatted(id)).andExpect(status().isOk())).path("id").asLong();
        json(put("/api/workspace-invitations/" + invite + "/accept"), owner, null).andExpect(status().isNotFound());
        json(get("/api/workspace-invitations/received"), outsider, null)
                .andExpect(jsonPath("$.body[0].id").value(invite));
        json(put("/api/workspace-invitations/" + invite + "/accept"), outsider, null).andExpect(status().isOk());
        json(get(path), outsider, null).andExpect(jsonPath("$.body.role").value("MEMBER"));
        json(put("/api/workspace-members/leave"), owner, """
                {"workspace_id":%d,"user_id":%d}
                """.formatted(id, workspace.path("owner_id").asLong())).andExpect(status().isForbidden());
    }

    @Test
    void smartStoreConnectReplacesLegacySamplesAndEnforcesWorkspaceAccess() throws Exception {
        var email = "store-owner@example.com";
        var memberEmail = "store-member@example.com";
        long userId = register(email);
        register(memberEmail);
        var user = userRepository.findById(userId).orElseThrow();
        user.setRole(UserRole.ADMIN);
        userRepository.save(user);
        var owner = login(email);
        var member = login(memberEmail);
        long id = body(json(post("/api/workspaces/register"), owner, """
                {"name":"스토어 테스트"}
                """).andExpect(status().isOk())).path("id").asLong();
        var path = "/api/workspaces/" + id + "/platforms";
        var naver = path + "/naver";
        var now = LocalDateTime.now();
        for (var platform : List.of(Platform.IMWEB, Platform.COUPANG, Platform.NAVER)) {
            connections.save(PlatformConnectionEntity.builder().workspaceId(id).platform(platform)
                    .account(platform.name()).linkedAt(now).build());
            records.save(PlatformRecordEntity.builder().workspaceId(id).platform(platform)
                    .kind(PlatformRecordEntity.Kind.ORDER).name("이전 스토어 주문").status("결제 완료").at(now).build());
        }

        var keys = new NaverCommerceModels.Credentials("qa-app", "$2a$10$abcdefghijklmnopqrstuv");
        var request = """
                {"account":"테스트 스마트스토어","client_id":"qa-app","client_secret":"%s"}
                """.formatted(keys.clientSecret());
        json(get(path), owner, null).andExpect(jsonPath("$.body.length()").value(0));
        json(get(path + "/totals"), owner, null).andExpect(jsonPath("$.body.length()").value(0));
        json(put(path + "/COUPANG/connection"), owner, "{\"account\":\"스토어\"}").andExpect(status().isNotFound());
        json(get(path + "/IMWEB/records"), owner, null).andExpect(status().isNotFound());
        json(get(path + "/coupang/products"), owner, null).andExpect(status().isNotFound());
        json(put(path + "/NAVER/connection"), owner, "{\"account\":\"목업\"}").andExpect(status().isBadRequest());
        json(put(naver + "/connection"), member, request).andExpect(status().isForbidden());
        verify(naverClient, never()).token(any());

        when(naverClient.token(keys)).thenReturn(new NaverCommerceModels.Token("provider-token", 10800L));
        when(naverClient.products("provider-token", null, 1, 1)).thenReturn(new NaverCommerceModels.ProductPage(List.of(), 0));
        json(put(naver + "/connection"), owner, request).andExpect(status().isOk())
                .andExpect(jsonPath("$.body.demo").value(false))
                .andExpect(jsonPath("$.body.account").value("테스트 스마트스토어"))
                .andExpect(jsonPath("$.body.client_secret").doesNotExist())
                .andExpect(jsonPath("$.body.access_token").doesNotExist());
        assertThat(jdbc.queryForObject("select client_secret from naver_credentials where workspace_id = ?", String.class, id))
                .isNotBlank().doesNotContain(keys.clientSecret());
        json(get(path), owner, null).andExpect(jsonPath("$.body.length()").value(1))
                .andExpect(jsonPath("$.body[0].platform").value("NAVER"));
        json(get(naver + "/products"), member, null).andExpect(status().isForbidden());

        long invitation = body(json(post("/api/workspace-invitations"), owner, """
                {"workspace_id":%d,"email":"%s"}
                """.formatted(id, memberEmail)).andExpect(status().isOk())).path("id").asLong();
        json(put("/api/workspace-invitations/" + invitation + "/accept"), member, null).andExpect(status().isOk());
        json(delete(naver + "/connection"), member, null).andExpect(status().isForbidden());

        var product = new NaverCommerceModels.Product("312", "301", "STOREFARM", "실계정 상품", "SALE", 9000L, null, 5);
        var first = new NaverCommerceModels.ProductPage(List.of(new NaverCommerceModels.ProductGroup(List.of(product))), 2);
        when(naverClient.products("provider-token", 301L, 1, 25)).thenReturn(first);
        json(get(naver + "/products").param("originNumber", "301"), member, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.body.has_next").value(true)).andExpect(jsonPath("$.body.rows[0].name").value("실계정 상품"));
        verify(naverClient).token(keys);

        var replacement = new NaverCommerceModels.Credentials("other-app", keys.clientSecret());
        when(naverClient.token(replacement)).thenThrow(new ApiException(NaverCommerceErrorCode.TOKEN_REJECTED));
        json(put(naver + "/connection"), owner, request.replace("qa-app", replacement.clientId()))
                .andExpect(status().isUnprocessableEntity());
        when(naverClient.products("provider-token", null, 1, 25)).thenThrow(new ApiException(NaverCommerceErrorCode.TOKEN_EXPIRED));
        when(naverClient.token(keys)).thenReturn(new NaverCommerceModels.Token("refreshed-token", 10800L));
        when(naverClient.products("refreshed-token", null, 1, 25)).thenReturn(first);
        json(get(naver + "/products"), member, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.body.rows[0].name").value("실계정 상품"));

        json(get("/api/admin/connections").param("workspaceId", Long.toString(id)), owner, null)
                .andExpect(jsonPath("$.body.total_items").value(1));
        json(get("/api/admin/records").param("workspaceId", Long.toString(id)), owner, null)
                .andExpect(jsonPath("$.body.total_items").value(0));
        json(delete(naver + "/connection"), owner, null).andExpect(status().isOk());
        json(get(naver + "/products"), owner, null).andExpect(status().isNotFound());
        assertThat(jdbc.queryForList("select id from naver_credentials where workspace_id = ?", id)).isEmpty();
    }

    @Test
    void threadsConnectionBindsTheAuthorizationToTheOwnerAndDeletesRevokedAccess() throws Exception {
        var ownerEmail = "threads-owner@example.com";
        var memberEmail = "threads-member@example.com";
        register(ownerEmail);
        register(memberEmail);
        var owner = login(ownerEmail);
        var member = login(memberEmail);
        long workspaceId = body(json(post("/api/workspaces/register"), owner, """
                {"name":"Threads 테스트"}
                """).andExpect(status().isOk())).path("id").asLong();
        long invitation = body(json(post("/api/workspace-invitations"), owner, """
                {"workspace_id":%d,"email":"%s"}
                """.formatted(workspaceId, memberEmail)).andExpect(status().isOk())).path("id").asLong();
        json(put("/api/workspace-invitations/" + invitation + "/accept"), member, null).andExpect(status().isOk());

        var platforms = "/api/workspaces/" + workspaceId + "/platforms";
        var threads = platforms + "/threads";
        connections.save(PlatformConnectionEntity.builder().workspaceId(workspaceId).platform(Platform.THREADS)
                .account("샘플 계정").linkedAt(LocalDateTime.now()).build());
        json(get(platforms), owner, null).andExpect(jsonPath("$.body.length()").value(0));
        json(post(threads + "/mock-posts"), owner, """
                {"content":"샘플"}
                """).andExpect(status().isNotFound());

        when(threadsClient.authorizationUri(anyString())).thenReturn(URI.create("https://threads.com/oauth/authorize"));
        json(post(threads + "/oauth/start"), member, null).andExpect(status().isForbidden());
        var start = body(json(post(threads + "/oauth/start"), owner, null).andExpect(status().isOk()));
        var state = start.path("state").asString();
        var finish = """
                {"state":"%s","code":"one-time-code"}
                """.formatted(state);
        json(get("/api/oauth/threads/callback").param("state", state).param("code", "a+b"), null, null)
                .andExpect(status().isSeeOther()).andExpect(header().string("Location",
                        "http://localhost:8700/threads/oauth/callback#state=" + state + "&code=a%2Bb"));
        json(post(threads + "/oauth/exchange"), member, finish).andExpect(status().isForbidden());
        json(post(threads + "/oauth/exchange"), owner, finish.replace(state, "00000000-0000-4000-8000-000000000000"))
                .andExpect(status().isBadRequest());
        verify(threadsClient, never()).exchangeCode(anyString());

        when(threadsClient.exchangeCode("one-time-code")).thenReturn(new ThreadsApiModels.ShortToken("short-token", "101"));
        when(threadsClient.longLivedToken("short-token")).thenReturn(new ThreadsApiModels.Token("live-token", 5184000L));
        when(threadsClient.profile("live-token")).thenReturn(new ThreadsApiModels.Profile("101", "qa.store"));
        json(post(threads + "/oauth/exchange"), owner, finish).andExpect(status().isOk())
                .andExpect(jsonPath("$.body.account").value("@qa.store"))
                .andExpect(jsonPath("$.body.access_token").doesNotExist());
        json(post(threads + "/oauth/exchange"), owner, finish).andExpect(status().isBadRequest());
        verify(threadsClient).exchangeCode("one-time-code");

        var old = connections.findByWorkspaceIdAndPlatform(workspaceId, Platform.THREADS).orElseThrow();
        assertThat(jdbc.queryForObject("select access_token from platform_connections where id = ?", String.class, old.getId()))
                .isNotBlank().doesNotContain("live-token");
        old.setTokenExpiresAt(LocalDateTime.now(ZoneOffset.UTC).plusDays(3));
        connections.save(old);

        when(threadsClient.refresh("live-token")).thenReturn(new ThreadsApiModels.Token("renewed-token", 5184000L));
        when(threadsClient.posts("renewed-token", "101", "old+=", 25)).thenReturn(new ThreadsApiModels.PostPage(
                List.of(new ThreadsApiModels.Post("778", "실제 게시글", "TEXT_POST", "2026-12-06T10:00:00+0000",
                        "https://www.threads.com/@qa.store/post/abc")),
                new ThreadsApiModels.Paging("https://graph.threads.com/next", new ThreadsApiModels.Cursors("page2"))));
        json(get(threads + "/posts"), member, null).andExpect(status().isForbidden());
        json(get(threads + "/posts").param("after", "old+="), owner, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.body.posts[0].text").value("실제 게시글"))
                .andExpect(jsonPath("$.body.next_cursor").value("page2"));
        verify(threadsClient).refresh("live-token");

        var content = """
                {"text":"메타몬에서 발행"}
                """;
        json(post(threads + "/posts"), member, content).andExpect(status().isForbidden());
        json(post(threads + "/posts"), owner, """
                {"text":"%s"}
                """.formatted("😀".repeat(126))).andExpect(status().isBadRequest());
        when(threadsClient.createText("renewed-token", "101", "메타몬에서 발행")).thenReturn("991");
        when(threadsClient.publish("renewed-token", "101", "991")).thenReturn("1234");
        json(post(threads + "/posts"), owner, content).andExpect(status().isOk())
                .andExpect(jsonPath("$.body.id").value("1234"));

        var deletion = "/api/oauth/threads/data-deletion";
        mvc.perform(post(deletion).contentType(MediaType.APPLICATION_FORM_URLENCODED).param("signed_request", "invalid"))
                .andExpect(status().isBadRequest());
        assertThat(connections.findByWorkspaceIdAndPlatform(workspaceId, Platform.THREADS)).isPresent();
        var receipt = mapper.readTree(mvc.perform(post(deletion).contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("signed_request", signedThreadsEvent("101")))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray());
        var code = receipt.path("confirmation_code").asString();
        mvc.perform(get("/api/oauth/threads/deletion-status").param("code", code)).andExpect(status().isOk());
        mvc.perform(get("/api/oauth/threads/deletion-status").param("code", "a".repeat(64))).andExpect(status().isNotFound());
        json(get(threads + "/posts"), owner, null).andExpect(status().isNotFound());
    }

    private String signedThreadsEvent(String accountId) throws Exception {
        var base64 = Base64.getUrlEncoder().withoutPadding();
        var payload = base64.encodeToString("""
                {"algorithm":"HMAC-SHA256","user_id":"%s","issued_at":%d}
                """.formatted(accountId, Instant.now().plusSeconds(2).getEpochSecond()).getBytes(StandardCharsets.UTF_8));
        var signer = Mac.getInstance("HmacSHA256");
        signer.init(new SecretKeySpec("threads-test-secret".getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return base64.encodeToString(signer.doFinal(payload.getBytes(StandardCharsets.US_ASCII))) + "." + payload;
    }

    @Test
    void adminCanAnswerTicketsAndMemberCannotUseAdminEndpoints() throws Exception {
        register("operator@example.com");
        long memberId = register("customer@example.com");
        var customer = login("customer@example.com");
        var operator = userRepository.findAll().stream().filter(user -> user.getEmail().equals("operator@example.com"))
                .findFirst().orElseThrow();
        operator.setRole(UserRole.ADMIN);
        userRepository.save(operator);
        var admin = login("operator@example.com");

        long workspace = body(json(post("/api/workspaces/register"), customer, """
                {"name":"문의 테스트"}
                """).andExpect(status().isOk())).path("id").asLong();
        var path = "/api/workspaces/" + workspace;
        long ticket = body(json(post(path + "/tickets"), customer, """
                {"title":"연동 문의","category":"PLATFORM","message":"광고 계정을 연결하고 싶어요."}
                """).andExpect(status().isOk())).path("id").asLong();

        json(get("/api/admin/dashboard"), customer, null).andExpect(status().isForbidden());
        json(get("/api/admin/dashboard"), admin, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.body.signups.length()").value(7));
        json(get("/api/admin/tickets?workspaceId=" + workspace), admin, null)
                .andExpect(jsonPath("$.body.total_items").value(1));
        json(put("/api/admin/tickets/" + ticket + "/answer"), admin, """
                {"answer":"연동 관리 화면에서 Meta 계정을 연결해 주세요."}
                """).andExpect(status().isOk());
        json(get(path + "/tickets"), customer, null).andExpect(jsonPath("$.body[0].status").value("ANSWERED"));
        json(put("/api/admin/users/" + memberId), admin, """
                {"role":"USER","status":"UNREGISTERED"}
                """).andExpect(status().isOk());
        json(get(path), customer, null).andExpect(status().isUnauthorized());
    }

    @Test
    void savesPreferencesAndStudioDraftAndRevokesRefreshToken() throws Exception {
        register("creator@example.com");
        var session = body(json(post("/open-api/users/login"), null, """
                {"email":"creator@example.com","password":"test-password"}
                """).andExpect(status().isOk()));
        var token = session.path("access_token").asString();
        var refresh = session.path("refresh_token").asString();

        json(get("/api/users/me/preferences"), token, null)
                .andExpect(jsonPath("$.body.email_updates").value(true));
        json(put("/api/users/me/preferences"), token, """
                {"email_updates":false,"weekly_digest":true}
                """).andExpect(status().isOk());
        json(get("/api/users/me/preferences"), token, null)
                .andExpect(jsonPath("$.body.email_updates").value(false))
                .andExpect(jsonPath("$.body.weekly_digest").value(true));
        json(put("/api/users/me"), token, """
                {"name":"소재 담당자"}
                """).andExpect(jsonPath("$.body.name").value("소재 담당자"));

        long workspace = body(json(post("/api/workspaces/register"), token, """
                {"name":"스튜디오 테스트"}
                """).andExpect(status().isOk())).path("id").asLong();
        var path = "/api/workspaces/" + workspace;
        register("studio-teammate@example.com");
        var teammate = login("studio-teammate@example.com");
        long invitationId = body(json(post("/api/workspace-invitations"), token, """
                {"workspace_id":%d,"email":"studio-teammate@example.com"}
                """.formatted(workspace)).andExpect(status().isOk())).path("id").asLong();
        json(put("/api/workspace-invitations/" + invitationId + "/accept"), teammate, null).andExpect(status().isOk());

        var jpeg = new byte[]{(byte) 0xff, (byte) 0xd8, (byte) 0xff, (byte) 0xd9};
        var png = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB), "png", png);
        var source = new MockMultipartFile("file", "mug.png", "image/png", png.toByteArray());
        var imagesPath = path + "/drafts/product-images";
        long productImageId = body(mvc.perform(multipart(imagesPath).file(source).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.body.name").value("mug.png"))).path("id").asLong();
        json(get(imagesPath), teammate, null).andExpect(jsonPath("$.body[0].id").value(productImageId));
        json(get(imagesPath + "/" + productImageId), token, null)
                .andExpect(content().contentType("image/png")).andExpect(content().bytes(png.toByteArray()));
        var invalid = new MockMultipartFile("file", "wrong.png", "image/png", new byte[]{0, 1, 2});
        mvc.perform(multipart(imagesPath).file(invalid).header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());

        when(openAiImageClient.edit(contains("머그"), eq("1024x1536"), eq(png.toByteArray()), eq(MediaType.IMAGE_PNG))).thenReturn(jpeg);
        var preview = body(json(post(path + "/drafts/preview"), token, """
                {"product":"머그","description":"손잡이가 편한 머그","format":"VERTICAL","product_image_id":%d}
                """.formatted(productImageId)).andExpect(status().isOk()));
        long imageId = preview.path("image_id").asLong();
        var imagePath = path + "/drafts/images/" + imageId;
        json(get(imagePath), token, null)
                .andExpect(status().isOk()).andExpect(content().contentType("image/jpeg")).andExpect(content().bytes(jpeg));
        json(get(imagePath), teammate, null).andExpect(status().isNotFound());

        var saveRequest = mapper.writeValueAsString(preview);
        long draftId = body(json(post(path + "/drafts"), token, saveRequest).andExpect(status().isOk())).path("id").asLong();
        json(post(path + "/drafts"), token, saveRequest).andExpect(jsonPath("$.body.id").value(draftId));
        json(get(imagePath), teammate, null).andExpect(status().isOk()).andExpect(content().bytes(jpeg));
        json(get(path + "/drafts"), token, null).andExpect(jsonPath("$.body[0].title").value("머그"));
        json(get(path + "/activity?kind=CONTENT"), token, null)
                .andExpect(jsonPath("$.body.total_items").value(1));

        json(get("/open-api/tokens/refresh"), refresh, null).andExpect(status().isOk());
        json(post("/open-api/tokens/logout"), refresh, null).andExpect(status().isOk());
        json(get("/open-api/tokens/refresh"), refresh, null).andExpect(status().is4xxClientError());
    }

    @Test
    void connectsAuthorizedMetaAccountAndReadsRealAdsWithoutExposingToken() throws Exception {
        register("meta-owner@example.com");
        register("meta-teammate@example.com");
        var owner = login("meta-owner@example.com");
        var teammate = login("meta-teammate@example.com");

        long workspaceId = body(json(post("/api/workspaces/register"), owner, """
                {"name":"Meta OAuth Test"}
                """).andExpect(status().isOk())).path("id").asLong();
        var workspace = "/api/workspaces/" + workspaceId;
        var meta = workspace + "/platforms/meta";
        json(put(workspace + "/platforms/META/connection"), owner, """
                {"account":"Old sample"}
                """).andExpect(status().isOk());
        var invitation = body(json(post("/api/workspace-invitations"), owner, """
                {"workspace_id":%d,"email":"meta-teammate@example.com"}
                """.formatted(workspaceId)).andExpect(status().isOk())).path("id").asLong();
        json(put("/api/workspace-invitations/" + invitation + "/accept"), teammate, null).andExpect(status().isOk());

        when(metaGraphClient.authorizationUri(anyString())).thenReturn(URI.create("https://www.facebook.com/v27.0/dialog/oauth"));
        when(metaGraphClient.exchangeCode("authorization-code")).thenReturn(new MetaGraphModels.Token("server-token", 3600L));
        when(metaGraphClient.accounts("server-token", null))
                .thenReturn(new MetaGraphModels.Page<>(List.of(new MetaGraphModels.Account("act_123", "Real Inventory", "USD")), null));
        when(metaGraphClient.ads("server-token", "act_123", MetaGraphClient.AdEdge.CAMPAIGN, null))
                .thenReturn(new MetaGraphModels.Page<>(List.of(new MetaGraphModels.Ad("456", "Live Campaign", "ACTIVE", null, null, null)), null));
        when(metaGraphClient.spend("server-token", "act_123"))
                .thenReturn(new MetaGraphModels.Page<>(List.of(new MetaGraphModels.Insight(new BigDecimal("42.75"), "USD")), null));

        json(post(meta + "/oauth/start"), teammate, null).andExpect(status().isForbidden());
        var flow = body(json(post(meta + "/oauth/start"), owner, null).andExpect(status().isOk()));
        var state = flow.path("state").asString();
        mvc.perform(get("/api/oauth/facebook/callback").param("state", state).param("code", "code+="))
                .andExpect(status().isSeeOther())
                .andExpect(header().string("Location", "http://localhost:8700/meta/oauth/callback#state=" + state + "&code=code%2B%3D"));
        mvc.perform(get("/open-api/v1/meta/callback").param("state", state).param("code", "authorization-code"))
                .andExpect(status().isSeeOther())
                .andExpect(header().string("Location", "http://localhost:8700/meta/oauth/callback#state=" + state + "&code=authorization-code"));
        var exchange = """
                {"state":"%s","code":"authorization-code"}
                """.formatted(state);
        json(post(meta + "/oauth/exchange"), teammate, exchange).andExpect(status().isForbidden());
        long flowId = body(json(post(meta + "/oauth/exchange"), owner, exchange).andExpect(status().isOk())
                .andExpect(jsonPath("$.body.accounts[0].id").value("act_123"))).path("flow_id").asLong();
        json(post(meta + "/oauth/exchange"), owner, exchange).andExpect(status().isBadRequest());
        json(post(meta + "/oauth/account"), owner, """
                {"flow_id":%d,"account_id":"act_999"}
                """.formatted(flowId)).andExpect(status().isForbidden());
        json(post(meta + "/oauth/account"), owner, """
                {"flow_id":%d,"account_id":"act_123"}
                """.formatted(flowId)).andExpect(status().isOk())
                .andExpect(jsonPath("$.body.demo").value(false))
                .andExpect(jsonPath("$.body.external_account_id").value("act_123"))
                .andExpect(jsonPath("$.body.access_token").doesNotExist());
        json(get(workspace + "/platforms/META/records"), teammate, null).andExpect(jsonPath("$.body.total_items").value(0));
        json(get(meta + "/marketing/ads?kind=CAMPAIGN"), teammate, null)
                .andExpect(jsonPath("$.body.records[0].name").value("Live Campaign"));
        json(get(meta + "/marketing/spend"), owner, null).andExpect(jsonPath("$.body.spend").value(42.75));
        var adPath = meta + "/marketing/ads/222";
        var story = mapper.readTree("""
                {"page_id":"100","link_data":{"name":"Before","message":"Old copy","link":"https://example.com/old","image_hash":"photo",
                "call_to_action":{"type":"SHOP_NOW","value":{"link":"https://example.com/old"}}}}
                """);
        var existing = new MetaGraphModels.Creative("333", null, story, null, null, "utm_source=meta");
        when(metaGraphClient.canManageAds("server-token")).thenReturn(true);
        when(metaGraphClient.adDetails("server-token", "222"))
                .thenReturn(new MetaGraphModels.AdDetails("222", "123", "Ad before editing", "ACTIVE", existing));
        when(metaGraphClient.createCreativeFromStory(eq("server-token"), eq("act_123"), eq("Edited ad"),
                argThat(spec -> spec.path("link_data").path("call_to_action").path("value").path("link").asString()
                        .equals("https://example.com/new")), eq("utm_source=meta"))).thenReturn("334");
        json(get(adPath), owner, null).andExpect(jsonPath("$.body.creative.headline").value("Before"));
        var edit = """
                {"name":"Edited ad","status":"PAUSED","creative":{"id":"333","headline":"After","primary_text":"New copy","destination_url":"https://example.com/new"}}
                """;
        json(put(adPath), teammate, edit).andExpect(status().isForbidden());
        json(put(adPath), owner, edit).andExpect(status().isOk());
        verify(metaGraphClient).editAd("server-token", "222", "Edited ad", "PAUSED", "334");
        when(metaGraphClient.adDetails("server-token", "777"))
                .thenReturn(new MetaGraphModels.AdDetails("777", "different-account", "Another account ad", "ACTIVE", null));
        json(put(meta + "/marketing/ads/777"), owner, edit).andExpect(status().isNotFound());

        json(delete(workspace + "/platforms/META/connection"), teammate, null).andExpect(status().isForbidden());
        json(delete(workspace + "/platforms/META/connection"), owner, null).andExpect(status().isOk());
        json(get(meta + "/marketing/spend"), owner, null).andExpect(status().isNotFound());
    }

    @Test
    void publishesWithUserBudgetAndOnlyPausesOriginalAfterReplacementIsActive() throws Exception {
        register("publisher@example.com");
        var owner = login("publisher@example.com");
        long workspaceId = body(json(post("/api/workspaces/register"), owner, """
                {"name":"광고 자동화 테스트"}
                """).andExpect(status().isOk())).path("id").asLong();
        var workspace = "/api/workspaces/" + workspaceId;
        var meta = workspace + "/platforms/meta";
        when(metaGraphClient.authorizationUri(anyString())).thenReturn(URI.create("https://www.facebook.com/v27.0/dialog/oauth"));
        when(metaGraphClient.exchangeCode("publish-code")).thenReturn(new MetaGraphModels.Token("publisher-token", 3600L));
        when(metaGraphClient.accounts("publisher-token", null))
                .thenReturn(new MetaGraphModels.Page<>(List.of(new MetaGraphModels.Account("act_999", "Publisher Ads", "KRW")), null));
        var state = body(json(post(meta + "/oauth/start"), owner, null).andExpect(status().isOk())).path("state").asString();
        long flowId = body(json(post(meta + "/oauth/exchange"), owner, """
                {"state":"%s","code":"publish-code"}
                """.formatted(state)).andExpect(status().isOk())).path("flow_id").asLong();
        json(post(meta + "/oauth/account"), owner, """
                {"flow_id":%d,"account_id":"act_999"}
                """.formatted(flowId)).andExpect(status().isOk());

        long draftId = body(json(post(meta + "/ads"), owner, """
                {"name":"세라믹 컵","headline":"새 컵","content":"세라믹 소재 컵","destination_url":"https://example.com/cup"}
                """).andExpect(status().isOk())).path("id").asLong();

        when(metaGraphClient.canManageAds("publisher-token")).thenReturn(true);
        when(metaGraphClient.managedPages("publisher-token", null)).thenReturn(new MetaGraphModels.Page<>(
                List.of(new MetaGraphModels.AdvertisingPage("100", "상품 페이지", List.of("ADVERTISE"))), null));
        var publish = """
                {"draft_id":%d,"daily_budget":12500,"page_id":"100"}
                """.formatted(draftId);
        long id = body(json(post(meta + "/publishing"), owner, publish).andExpect(status().isOk())
                .andExpect(jsonPath("$.body.state").value("QUEUED"))).path("id").asLong();
        json(post(meta + "/publishing"), owner, publish).andExpect(jsonPath("$.body.id").value(id));

        var jpeg = new byte[]{(byte) 0xff, (byte) 0xd8, (byte) 0xff, (byte) 0xd9};
        when(adPlanner.plan(anyString(), eq("https://example.com/cup"), eq(List.of("KR")), eq("KRW")))
                .thenReturn(new OpenAiAdPlanner.Plan(true, "KR", "LANDING_PAGE_VIEWS", "AUTOMATIC", "SHOP_NOW",
                        "세라믹 컵", "세라믹 소재 컵을 만나보세요."));
        when(openAiImageClient.generate(anyString(), eq("1024x1024"))).thenReturn(jpeg);
        when(metaGraphClient.createPausedCampaign("publisher-token", "act_999", "세라믹 컵")).thenReturn("201");
        when(metaGraphClient.createPausedAdSet("publisher-token", "act_999", "201", "세라믹 컵",
                12500L, "KR", "LANDING_PAGE_VIEWS", "AUTOMATIC")).thenReturn("202");
        when(metaGraphClient.uploadImage("publisher-token", "act_999", jpeg)).thenReturn("image-one", "image-two");
        when(metaGraphClient.createCreative(eq("publisher-token"), eq("act_999"), eq("100"), matches("AI_[0-9]{8}_세라믹 컵"), eq("세라믹 컵"),
                eq("세라믹 소재 컵을 만나보세요."), eq("https://example.com/cup"), eq("SHOP_NOW"), eq("image-one"))).thenReturn("203");
        when(metaGraphClient.createCreative(eq("publisher-token"), eq("act_999"), eq("100"), matches("AI_[0-9]{8}_세라믹 컵"), eq("세라믹 컵"),
                eq("세라믹 소재 컵을 만나보세요."), eq("https://example.com/cup"), eq("SHOP_NOW"), eq("image-two"))).thenReturn("204");
        when(metaGraphClient.createPausedAd(eq("publisher-token"), eq("act_999"), matches("AI_[0-9]{8}_세라믹 컵"), eq("202"), eq("203"))).thenReturn("301");
        when(metaGraphClient.createPausedAd(eq("publisher-token"), eq("act_999"), matches("AI_[0-9]{8}_세라믹 컵"), eq("202"), eq("204"))).thenReturn("302");

        automation.progress();
        json(get(meta + "/publishing"), owner, null).andExpect(jsonPath("$.body[0].state").value("LIVE"))
                .andExpect(jsonPath("$.body[0].active_ad_id").value("301"));
        verify(metaGraphClient).setActive("publisher-token", "301", true);
        var row = adDeployments.findById(id).orElseThrow();
        row.setActiveSince(Instant.now().minus(8, ChronoUnit.DAYS));
        adDeployments.save(row);

        when(metaGraphClient.delivery("publisher-token", "301")).thenReturn(new MetaGraphModels.AdDelivery("999", "ACTIVE", "ACTIVE", "AI_20261207_세라믹 컵"));
        when(metaGraphClient.performance("publisher-token", "301")).thenReturn(new MetaGraphModels.Page<>(
                List.of(new MetaGraphModels.Performance(1500L, 5L, BigDecimal.TEN)), null));
        var dated = LocalDate.of(2026, 12, 7);
        automation.evaluate(dated);
        automation.evaluate(dated);
        verify(metaGraphClient).performance("publisher-token", "301");
        json(get(meta + "/publishing"), owner, null).andExpect(jsonPath("$.body[0].candidate_ad_id").value("302"));
        when(metaGraphClient.delivery("publisher-token", "302")).thenReturn(
                new MetaGraphModels.AdDelivery("999", "PAUSED", "PAUSED", "AI_20261207_세라믹 컵"),
                new MetaGraphModels.AdDelivery("999", "ACTIVE", "PENDING_REVIEW", "AI_20261207_세라믹 컵"),
                new MetaGraphModels.AdDelivery("999", "ACTIVE", "ACTIVE", "AI_20261207_세라믹 컵"));
        automation.progress();
        automation.progress();
        verify(metaGraphClient, never()).setActive("publisher-token", "301", false);
        automation.progress();
        verify(metaGraphClient).setActive("publisher-token", "301", false);
        json(get(meta + "/publishing"), owner, null).andExpect(jsonPath("$.body[0].active_ad_id").value("302"))
                .andExpect(jsonPath("$.body[0].daily_budget").value(12500))
                .andExpect(jsonPath("$.body[0].state").value("LIVE"));

        row = adDeployments.findById(id).orElseThrow();
        row.setActiveSince(Instant.now().minus(8, ChronoUnit.DAYS));
        adDeployments.save(row);
        when(metaGraphClient.performance("publisher-token", "302")).thenReturn(new MetaGraphModels.Page<>(
                List.of(new MetaGraphModels.Performance(1500L, 2L, BigDecimal.TEN)), null));
        when(metaGraphClient.createPausedAd(eq("publisher-token"), eq("act_999"), matches("AI_[0-9]{8}_세라믹 컵"), eq("202"), eq("204"))).thenReturn("303");
        when(metaGraphClient.delivery("publisher-token", "303")).thenReturn(
                new MetaGraphModels.AdDelivery("999", "PAUSED", "PAUSED", "AI_20261207_세라믹 컵"),
                new MetaGraphModels.AdDelivery("999", "ACTIVE", "DISAPPROVED", "AI_20261207_세라믹 컵"));
        automation.evaluate(dated.plusDays(1));
        automation.progress();
        automation.progress();

        verify(metaGraphClient, never()).setActive("publisher-token", "302", false);
        verify(metaGraphClient).setActive("publisher-token", "303", false);
        json(get(meta + "/publishing"), owner, null).andExpect(jsonPath("$.body[0].active_ad_id").value("302"))
                .andExpect(jsonPath("$.body[0].candidate_ad_id").doesNotExist())
                .andExpect(jsonPath("$.body[0].state").value("LIVE"));

        when(metaGraphClient.delivery("publisher-token", "302"))
                .thenReturn(new MetaGraphModels.AdDelivery("999", "ACTIVE", "ACTIVE", "수동으로 관리하는 광고"));
        automation.evaluate(dated.plusDays(2));
        verify(metaGraphClient).performance("publisher-token", "302");
        verify(metaGraphClient, never()).setActive("publisher-token", "302", false);
    }

    private long register(String email) throws Exception {
        return body(json(post("/open-api/users/register"), null, """
                {"name":"테스트 사용자","email":"%s","password":"test-password"}
                """.formatted(email)).andExpect(status().isOk())).path("id").asLong();
    }

    private String login(String email) throws Exception {
        return body(json(post("/open-api/users/login"), null, """
                {"email":"%s","password":"test-password"}
                """.formatted(email)).andExpect(status().isOk())).path("access_token").asString();
    }

    private ResultActions json(MockHttpServletRequestBuilder request, String token, String json) throws Exception {
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        if (json != null) {
            request.contentType("application/json").content(json);
        }
        return mvc.perform(request);
    }

    private JsonNode body(ResultActions action) throws Exception {
        return mapper.readTree(action.andReturn().getResponse().getContentAsByteArray()).path("body");
    }
}
