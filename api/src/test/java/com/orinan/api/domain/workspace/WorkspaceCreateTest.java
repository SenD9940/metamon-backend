package com.orinan.api.domain.workspace;

import com.orinan.api.external.openai.client.OpenAiImageClient;
import com.orinan.api.external.meta.client.MetaGraphClient;
import com.orinan.api.external.meta.model.MetaGraphModels;
import com.orinan.api.external.openai.client.OpenAiAdPlanner;
import com.orinan.api.domain.metaad.business.MetaAdAutomationBusiness;
import com.orinan.api.domain.metaad.scheduler.MetaAdAutomationScheduler;
import com.orinan.db.metaad.MetaAdDeploymentRepository;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;
import com.orinan.db.user.UserRepository;
import com.orinan.db.user.enums.UserRole;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.mockito.ArgumentMatchers.anyString;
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
        "aes.key.personal-data-key=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=",
        "aes.key.search-hmac-key=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=",
        "token.secret.key=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=",
        "token.access-token.plus-hour=1",
        "token.refresh-token.plus-hour=24",
        "metamon.billing.test-enabled=true"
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
    void workspaceRoutesEnforceMembershipAndPersistDraftHierarchy() throws Exception {
        register("owner@example.com");
        register("outsider@example.com");
        var owner = login("owner@example.com");
        var outsider = login("outsider@example.com");

        var workspace = body(json(post("/api/workspaces/register"), owner, """
                {"name":"테스트 워크스페이스"}
                """).andExpect(status().isOk())
                .andExpect(jsonPath("$.body.role").value("MASTER"))
                .andExpect(jsonPath("$.body.pass_status").value("PENDING")));
        long id = workspace.path("id").asLong();
        var path = "/api/workspaces/" + id;
        json(get(path), outsider, null).andExpect(status().isForbidden());
        json(get("/api/workspaces"), owner, null).andExpect(jsonPath("$.body[0].id").value(id));
        json(put(path + "/platforms/META/connection"), owner, """
                {"account":"마케팅팀"}
                """).andExpect(status().isPaymentRequired());

        json(post(path + "/payments/test"), owner, """
                {"method":"CARD"}
                """).andExpect(status().isOk()).andExpect(jsonPath("$.body.amount").value(49500));
        json(post(path + "/payments/test"), owner, """
                {"method":"CARD"}
                """).andExpect(status().isConflict());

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
        json(post(otherPath + "/payments/test"), outsider, """
                {"method":"CARD"}
                """).andExpect(status().isOk());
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
                {"title":"결제 문의","category":"BILLING","message":"결제 내역을 확인하고 싶어요."}
                """).andExpect(status().isOk())).path("id").asLong();

        json(get("/api/admin/dashboard"), customer, null).andExpect(status().isForbidden());
        json(get("/api/admin/dashboard"), admin, null).andExpect(status().isOk())
                .andExpect(jsonPath("$.body.signups.length()").value(7));
        json(get("/api/admin/tickets?workspaceId=" + workspace), admin, null)
                .andExpect(jsonPath("$.body.total_items").value(1));
        json(put("/api/admin/tickets/" + ticket + "/answer"), admin, """
                {"answer":"이용권 화면에서 확인해 주세요."}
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
        json(post(path + "/payments/test"), token, """
                {"method":"TRANSFER"}
                """).andExpect(status().isOk());
        register("studio-teammate@example.com");
        var teammate = login("studio-teammate@example.com");
        long invitationId = body(json(post("/api/workspace-invitations"), token, """
                {"workspace_id":%d,"email":"studio-teammate@example.com"}
                """.formatted(workspace)).andExpect(status().isOk())).path("id").asLong();
        json(put("/api/workspace-invitations/" + invitationId + "/accept"), teammate, null).andExpect(status().isOk());

        var jpeg = new byte[]{(byte) 0xff, (byte) 0xd8, (byte) 0xff, (byte) 0xd9};
        when(openAiImageClient.generate(contains("머그"), eq("1024x1536"))).thenReturn(jpeg);
        var preview = body(json(post(path + "/drafts/preview"), token, """
                {"product":"머그","description":"손잡이가 편한 머그","format":"VERTICAL"}
                """).andExpect(status().isOk()));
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
        json(post(workspace + "/payments/test"), owner, """
                {"method":"CARD"}
                """).andExpect(status().isOk());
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
        json(post(workspace + "/payments/test"), owner, """
                {"method":"CARD"}
                """).andExpect(status().isOk());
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
        when(metaGraphClient.createCreative("publisher-token", "act_999", "100", "세라믹 컵", "세라믹 컵",
                "세라믹 소재 컵을 만나보세요.", "https://example.com/cup", "SHOP_NOW", "image-one")).thenReturn("203");
        when(metaGraphClient.createCreative("publisher-token", "act_999", "100", "세라믹 컵", "세라믹 컵",
                "세라믹 소재 컵을 만나보세요.", "https://example.com/cup", "SHOP_NOW", "image-two")).thenReturn("204");
        when(metaGraphClient.createPausedAd("publisher-token", "act_999", "세라믹 컵", "202", "203")).thenReturn("301");
        when(metaGraphClient.createPausedAd("publisher-token", "act_999", "세라믹 컵", "202", "204")).thenReturn("302");

        automation.progress();
        json(get(meta + "/publishing"), owner, null).andExpect(jsonPath("$.body[0].state").value("LIVE"))
                .andExpect(jsonPath("$.body[0].active_ad_id").value("301"));
        verify(metaGraphClient).setActive("publisher-token", "301", true);
        var row = adDeployments.findById(id).orElseThrow();
        row.setActiveSince(Instant.now().minus(8, ChronoUnit.DAYS));
        adDeployments.save(row);

        when(metaGraphClient.delivery("publisher-token", "301")).thenReturn(new MetaGraphModels.AdDelivery("999", "ACTIVE", "ACTIVE"));
        when(metaGraphClient.performance("publisher-token", "301")).thenReturn(new MetaGraphModels.Page<>(
                List.of(new MetaGraphModels.Performance(1500L, 5L, BigDecimal.TEN)), null));
        var dated = LocalDate.of(2026, 12, 7);
        automation.evaluate(dated);
        automation.evaluate(dated);
        verify(metaGraphClient).performance("publisher-token", "301");
        json(get(meta + "/publishing"), owner, null).andExpect(jsonPath("$.body[0].candidate_ad_id").value("302"));
        when(metaGraphClient.delivery("publisher-token", "302")).thenReturn(
                new MetaGraphModels.AdDelivery("999", "PAUSED", "PAUSED"),
                new MetaGraphModels.AdDelivery("999", "ACTIVE", "PENDING_REVIEW"),
                new MetaGraphModels.AdDelivery("999", "ACTIVE", "ACTIVE"));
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
        when(metaGraphClient.createPausedAd("publisher-token", "act_999", "세라믹 컵", "202", "204")).thenReturn("303");
        when(metaGraphClient.delivery("publisher-token", "303")).thenReturn(
                new MetaGraphModels.AdDelivery("999", "PAUSED", "PAUSED"),
                new MetaGraphModels.AdDelivery("999", "ACTIVE", "DISAPPROVED"));
        automation.evaluate(dated.plusDays(1));
        automation.progress();
        automation.progress();

        verify(metaGraphClient, never()).setActive("publisher-token", "302", false);
        verify(metaGraphClient).setActive("publisher-token", "303", false);
        json(get(meta + "/publishing"), owner, null).andExpect(jsonPath("$.body[0].active_ad_id").value("302"))
                .andExpect(jsonPath("$.body[0].candidate_ad_id").doesNotExist())
                .andExpect(jsonPath("$.body[0].state").value("LIVE"));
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
