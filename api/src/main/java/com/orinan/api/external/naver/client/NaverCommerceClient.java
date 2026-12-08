package com.orinan.api.external.naver.client;

import com.orinan.api.common.exception.ApiException;
import com.orinan.api.external.naver.error.NaverCommerceErrorCode;
import com.orinan.api.external.naver.model.NaverCommerceModels.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCrypt;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.util.UriBuilder;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

@Component
public class NaverCommerceClient {

    private static final DateTimeFormatter ORDER_TIME = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss.SSSXXX");

    private final RestClient rest;
    private final Clock clock;

    @Autowired
    public NaverCommerceClient(@Qualifier("naverCommerceRestClient") RestClient rest) {
        this(rest, Clock.systemUTC());
    }

    NaverCommerceClient(RestClient rest, Clock clock) {
        this.rest = rest;
        this.clock = clock;
    }

    public Token token(Credentials credentials) {
        var timestamp = clock.millis();
        String hash;
        try {
            hash = BCrypt.hashpw(credentials.clientId() + "_" + timestamp, credentials.clientSecret());
        } catch (IllegalArgumentException exception) {
            throw new ApiException(NaverCommerceErrorCode.TOKEN_REJECTED);
        }
        var form = new LinkedMultiValueMap<String, String>();
        form.add("grant_type", "client_credentials");
        form.add("type", "SELF");
        form.add("client_id", credentials.clientId());
        form.add("timestamp", Long.toString(timestamp));
        form.add("client_secret_sign", Base64.getUrlEncoder().encodeToString(hash.getBytes(StandardCharsets.UTF_8)));
        var token = call(() -> rest.post().uri("/v1/oauth2/token").contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .accept(MediaType.APPLICATION_JSON).body(form).retrieve().body(Token.class), true);
        if (token.accessToken() == null || token.accessToken().isBlank() || token.expiresIn() == null || token.expiresIn() <= 0) {
            throw new ApiException(NaverCommerceErrorCode.UNAVAILABLE);
        }
        return token;
    }

    public ProductPage products(String token, Long originProductNo, int page, int size) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("page", page);
        body.put("size", size);
        body.put("orderType", "NO");
        if (originProductNo != null) {
            body.put("searchKeywordType", "PRODUCT_NO");
            body.put("originProductNos", List.of(originProductNo));
        }
        return call(() -> rest.post().uri("/v1/products/search").headers(headers -> headers.setBearerAuth(token))
                .accept(MediaType.APPLICATION_JSON).contentType(MediaType.APPLICATION_JSON).body(body)
                .retrieve().body(ProductPage.class), false);
    }

    public OrderPage orders(String token, OffsetDateTime from, OffsetDateTime to, String status, int page, int size) {
        var response = call(() -> rest.get().uri(builder -> {
                    builder.path("/v1/pay-order/seller/product-orders")
                            .queryParam("from", "{from}").queryParam("to", "{to}")
                            .queryParam("rangeType", "ORDERED_DATETIME").queryParam("page", page)
                            .queryParam("pageSize", size).queryParam("quantityClaimCompatibility", true);
                    if (status != null) builder.queryParam("productOrderStatuses", status);
                    return builder.build(ORDER_TIME.format(from), ORDER_TIME.format(to));
                }).headers(headers -> headers.setBearerAuth(token))
                .accept(MediaType.APPLICATION_JSON).retrieve().body(OrderResponse.class), false);
        if (response.data() == null) throw new ApiException(NaverCommerceErrorCode.UNAVAILABLE);
        return response.data();
    }

    public SettlementPage settlements(String token, LocalDate from, LocalDate to, int page, int size) {
        return getReport("/v1/pay-settle/settle/daily", token, from, to, page, size, SettlementPage.class);
    }

    public SalesPage sales(String token, LocalDate from, LocalDate to, int page, int size) {
        return getReport("/v1/pay-settle/vat/daily", token, from, to, page, size, SalesPage.class);
    }

    private <T> T getReport(String path, String token, LocalDate from, LocalDate to, int page, int size, Class<T> type) {
        return call(() -> rest.get().uri(builder -> reportUri(builder, path, from, to, page, size))
                .headers(headers -> headers.setBearerAuth(token)).accept(MediaType.APPLICATION_JSON).retrieve().body(type), false);
    }

    private URI reportUri(UriBuilder builder, String path, LocalDate from, LocalDate to, int page, int size) {
        return builder.path(path).queryParam("startDate", from).queryParam("endDate", to)
                .queryParam("pageNumber", page).queryParam("pageSize", size).build();
    }

    private <T> T call(Supplier<T> request, boolean issuingToken) {
        try {
            var response = request.get();
            if (response == null) throw new ApiException(NaverCommerceErrorCode.UNAVAILABLE);
            return response;
        } catch (RestClientResponseException exception) {
            throw new ApiException(switch (exception.getStatusCode().value()) {
                case 400, 422 -> issuingToken ? NaverCommerceErrorCode.TOKEN_REJECTED : NaverCommerceErrorCode.QUERY_REJECTED;
                case 401 -> issuingToken ? NaverCommerceErrorCode.TOKEN_REJECTED : NaverCommerceErrorCode.TOKEN_EXPIRED;
                case 403 -> NaverCommerceErrorCode.ACCESS_DENIED;
                case 429 -> NaverCommerceErrorCode.RATE_LIMITED;
                default -> NaverCommerceErrorCode.UNAVAILABLE;
            });
        } catch (ResourceAccessException exception) {
            throw new ApiException(NaverCommerceErrorCode.TIMEOUT);
        } catch (RestClientException exception) {
            throw new ApiException(NaverCommerceErrorCode.UNAVAILABLE);
        }
    }
}
