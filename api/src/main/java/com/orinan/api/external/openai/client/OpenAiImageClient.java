package com.orinan.api.external.openai.client;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.orinan.api.common.exception.ApiException;
import com.orinan.api.external.openai.error.OpenAiImageErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import tools.jackson.databind.JsonNode;

import java.util.Base64;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class OpenAiImageClient {

    private static final int MAX_IMAGE_BYTES = 8 * 1024 * 1024;

    private final RestClient restClient;
    private final String apiKey;
    private final String model;

    public OpenAiImageClient(@Qualifier("openAiRestClient") RestClient restClient,
                             @Value("${metamon.openai.images.api-key}") String apiKey,
                             @Value("${metamon.openai.images.model}") String model) {
        this.restClient = restClient;
        this.apiKey = apiKey;
        this.model = model;
    }

    public byte[] generate(String prompt, String size) {
        return request("/images/generations", MediaType.APPLICATION_JSON, parameters(prompt, size));
    }

    public byte[] edit(String prompt, String size, byte[] reference, MediaType contentType) {
        var form = new MultipartBodyBuilder();
        parameters(prompt, size).forEach((key, value) -> form.part(key, value.toString()));
        var fileName = MediaType.IMAGE_PNG.equals(contentType) ? "product.png" : "product.jpg";
        form.part("image[]", new ByteArrayResource(reference)).filename(fileName).contentType(contentType);
        return request("/images/edits", MediaType.MULTIPART_FORM_DATA, form.build());
    }

    private Map<String, Object> parameters(String prompt, String size) {
        return Map.of(
                "model", model,
                "prompt", prompt,
                "size", size,
                "n", 1,
                "quality", "medium",
                "output_format", "jpeg",
                "output_compression", 85
        );
    }

    private byte[] request(String path, MediaType contentType, Object body) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new ApiException(OpenAiImageErrorCode.NOT_CONFIGURED);
        }
        try {
            var response = restClient.post()
                    .uri(path)
                    .headers(headers -> headers.setBearerAuth(apiKey.trim()))
                    .contentType(contentType)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(ImageResult.class);
            return decode(response);
        } catch (RestClientResponseException exception) {
            var status = exception.getStatusCode().value();
            var headers = exception.getResponseHeaders();
            log.warn("OpenAI image request failed with status {} (request ID {})",
                    status, headers == null ? null : headers.getFirst("x-request-id"));
            if (status == 429) {
                throw new ApiException(OpenAiImageErrorCode.RATE_LIMITED);
            }
            if (status == 400 && isContentRejected(exception)) {
                throw new ApiException(OpenAiImageErrorCode.CONTENT_REJECTED);
            }
            throw new ApiException(OpenAiImageErrorCode.PROVIDER_ERROR);
        } catch (ResourceAccessException exception) {
            log.warn("OpenAI image request could not complete ({})", exception.getMostSpecificCause().getClass().getSimpleName());
            throw new ApiException(OpenAiImageErrorCode.PROVIDER_TIMEOUT);
        } catch (RestClientException exception) {
            log.warn("OpenAI image response could not be read ({})", exception.getClass().getSimpleName());
            throw new ApiException(OpenAiImageErrorCode.PROVIDER_ERROR);
        }
    }

    private boolean isContentRejected(RestClientResponseException exception) {
        try {
            var response = exception.getResponseBodyAs(JsonNode.class);
            return response != null && "content_policy_violation".equals(response.path("error").path("code").asString());
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    private byte[] decode(ImageResult response) {
        if (response == null || response.data() == null || response.data().isEmpty() || response.data().getFirst() == null) {
            throw new ApiException(OpenAiImageErrorCode.PROVIDER_ERROR);
        }
        var encoded = response.data().getFirst().base64();
        if (encoded == null || encoded.length() > 4 * ((MAX_IMAGE_BYTES + 2) / 3)) {
            throw new ApiException(OpenAiImageErrorCode.PROVIDER_ERROR);
        }
        byte[] decoded;
        try {
            decoded = Base64.getDecoder().decode(encoded);
        } catch (IllegalArgumentException exception) {
            throw new ApiException(OpenAiImageErrorCode.PROVIDER_ERROR);
        }
        if (decoded.length < 4 || decoded.length > MAX_IMAGE_BYTES
                || (decoded[0] & 0xff) != 0xff || (decoded[1] & 0xff) != 0xd8 || (decoded[2] & 0xff) != 0xff) {
            throw new ApiException(OpenAiImageErrorCode.PROVIDER_ERROR);
        }
        return decoded;
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record ImageResult(List<ImageData> data) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    private record ImageData(@JsonProperty("b64_json") String base64) {
    }
}
