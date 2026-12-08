package com.orinan.api.external.openai;

import com.orinan.api.common.exception.ApiException;
import com.orinan.api.external.openai.client.OpenAiImageClient;
import com.orinan.api.external.openai.error.OpenAiImageErrorCode;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.Base64;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class OpenAiImageClientTest {

    @Test
    void sendsImageGenerationRequestAndDecodesJpeg() {
        var builder = RestClient.builder().baseUrl("https://api.openai.com/v1");
        var server = MockRestServiceServer.bindTo(builder).build();
        var client = new OpenAiImageClient(builder.build(), "fake-test-key", "gpt-image-2.6-flare");
        var jpeg = new byte[]{(byte) 0xff, (byte) 0xd8, (byte) 0xff, (byte) 0xd9};
        var encoded = Base64.getEncoder().encodeToString(jpeg);

        server.expect(requestTo("https://api.openai.com/v1/images/generations"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer fake-test-key"))
                .andExpect(jsonPath("$.model").value("gpt-image-2.6-flare"))
                .andExpect(jsonPath("$.prompt").value("Generate a product photo"))
                .andExpect(jsonPath("$.size").value("1024x1536"))
                .andExpect(jsonPath("$.output_format").value("jpeg"))
                .andRespond(withSuccess("""
                        {"created":123,"data":[{"b64_json":"%s"}],"output_format":"jpeg"}
                        """.formatted(encoded), MediaType.APPLICATION_JSON));

        assertThat(client.generate("Generate a product photo", "1024x1536")).containsExactly(jpeg);
        server.verify();
    }

    @Test
    void sendsProductReferenceAsMultipartImageEdit() {
        var builder = RestClient.builder().baseUrl("https://api.openai.com/v1");
        var server = MockRestServiceServer.bindTo(builder).build();
        var client = new OpenAiImageClient(builder.build(), "fake-test-key", "gpt-image-2.6-flare");
        var jpeg = new byte[]{(byte) 0xff, (byte) 0xd8, (byte) 0xff, (byte) 0xd9};

        server.expect(requestTo("https://api.openai.com/v1/images/edits"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentTypeCompatibleWith(MediaType.MULTIPART_FORM_DATA))
                .andExpect(content().string(containsString("name=\"image[]\"; filename=\"product.png\"")))
                .andExpect(content().string(containsString("1024x1024")))
                .andRespond(withSuccess("""
                        {"data":[{"b64_json":"%s"}]}
                        """.formatted(Base64.getEncoder().encodeToString(jpeg)), MediaType.APPLICATION_JSON));

        assertThat(client.edit("Preserve the product", "1024x1024", new byte[]{1, 2, 3}, MediaType.IMAGE_PNG)).containsExactly(jpeg);
        server.verify();
    }

    @Test
    void returnsConfigurationErrorWithoutMakingARequest() {
        var builder = RestClient.builder();
        var server = MockRestServiceServer.bindTo(builder).build();
        var client = new OpenAiImageClient(builder.build(), "", "gpt-image-2.6-flare");

        assertThatExceptionOfType(ApiException.class)
                .isThrownBy(() -> client.generate("Generate a product photo", "1024x1024"))
                .satisfies(exception -> assertThat(exception.getCodeIfs()).isEqualTo(OpenAiImageErrorCode.NOT_CONFIGURED));
        server.verify();
    }

    @Test
    void mapsProviderRateLimitToApiError() {
        var builder = RestClient.builder().baseUrl("https://api.openai.com/v1");
        var server = MockRestServiceServer.bindTo(builder).build();
        var client = new OpenAiImageClient(builder.build(), "fake-test-key", "gpt-image-2.6-flare");
        server.expect(requestTo("https://api.openai.com/v1/images/generations"))
                .andRespond(withRawStatus(429));

        assertThatExceptionOfType(ApiException.class)
                .isThrownBy(() -> client.generate("Generate a product photo", "1024x1024"))
                .satisfies(exception -> assertThat(exception.getCodeIfs()).isEqualTo(OpenAiImageErrorCode.RATE_LIMITED));
        server.verify();
    }
}
