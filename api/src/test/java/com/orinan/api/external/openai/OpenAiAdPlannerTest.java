package com.orinan.api.external.openai;

import com.orinan.api.external.openai.client.OpenAiAdPlanner;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class OpenAiAdPlannerTest {

    @Test
    void requestsStructuredSettingsAndParsesTheCompletedPlan() {
        var mapper = JsonMapper.builder().propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE).build();
        var builder = RestClient.builder().baseUrl("https://api.openai.com/v1");
        var server = MockRestServiceServer.bindTo(builder).build();
        var planner = new OpenAiAdPlanner(builder.build(), mapper, "test-key", "planner-test");

        server.expect(requestTo("https://api.openai.com/v1/responses"))
                .andExpect(header("Authorization", "Bearer test-key"))
                .andExpect(jsonPath("$.model").value("planner-test"))
                .andExpect(jsonPath("$.text.format.type").value("json_schema"))
                .andExpect(jsonPath("$.text.format.strict").value(true))
                .andExpect(jsonPath("$.text.format.schema.properties.country.enum[0]").value("KR"))
                .andRespond(withSuccess("""
                        {
                          "status": "completed",
                          "output": [{"type":"message","content":[
                            {"type":"output_text","text":"{\\"publishable\\":true,\\"country\\":\\"KR\\",\\"optimization_goal\\":\\"LINK_CLICKS\\",\\"placement\\":\\"FACEBOOK_FEED\\",\\"call_to_action\\":\\"SHOP_NOW\\",\\"headline\\":\\"Ceramic Cup\\",\\"primary_text\\":\\"Browse the ceramic cup.\\"}"}
                          ]}]
                        }
                        """, MediaType.APPLICATION_JSON));

        var result = planner.plan("Ceramic cup", "https://example.com", List.of("KR"), "KRW");
        assertThat(result).isEqualTo(new OpenAiAdPlanner.Plan(true, "KR", "LINK_CLICKS", "FACEBOOK_FEED",
                "SHOP_NOW", "Ceramic Cup", "Browse the ceramic cup."));
        server.verify();
    }
}
