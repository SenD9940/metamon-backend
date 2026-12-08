package com.orinan.api.domain.naver.business;

import com.orinan.api.common.annotation.Business;
import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.naver.controller.model.NaverRequests;
import com.orinan.api.domain.naver.controller.model.NaverResponses;
import com.orinan.api.domain.naver.converter.NaverConverter;
import com.orinan.api.domain.naver.error.NaverConnectionErrorCode;
import com.orinan.api.domain.platform.controller.model.PlatformResponses;
import com.orinan.api.external.naver.client.NaverCommerceClient;
import com.orinan.api.external.naver.error.NaverCommerceErrorCode;
import com.orinan.api.external.naver.model.NaverCommerceModels.Credentials;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.function.Function;

@Business
@RequiredArgsConstructor
public class NaverBusiness {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    private final NaverConnectionStore store;
    private final NaverCommerceClient client;
    private final NaverConverter converter;

    public PlatformResponses.Connection connect(String email, Long workspaceId, NaverRequests.Connect request) {
        store.requireOwner(email, workspaceId);
        var credentials = new Credentials(request.clientId(), request.clientSecret());
        var token = client.token(credentials);
        client.products(token.accessToken(), null, 1, 1);
        return store.connect(email, workspaceId, request.account().trim(), credentials, token);
    }

    public void disconnect(String email, Long workspaceId) {
        store.disconnect(email, workspaceId);
    }

    public NaverResponses.Page<NaverResponses.Product> products(String email, Long workspaceId, Long originNumber, int page, int size) {
        return fetch(email, workspaceId, token -> converter.toProducts(client.products(token, originNumber, page, size), page));
    }

    public NaverResponses.Page<NaverResponses.Order> orders(String email, Long workspaceId, LocalDate date,
                                                             NaverRequests.OrderStatus status, int page, int size) {
        var now = OffsetDateTime.now(SEOUL);
        if (date.isAfter(now.toLocalDate())) throw new ApiException(NaverConnectionErrorCode.DATE_INVALID);
        var from = date.atStartOfDay(SEOUL).toOffsetDateTime();
        var to = date.equals(now.toLocalDate()) ? now : from.plusDays(1).minusNanos(1_000_000);
        return fetch(email, workspaceId, token -> converter.toOrders(client.orders(token, from, to,
                status == null ? null : status.name(), page, size), page));
    }

    public NaverResponses.Page<NaverResponses.Settlement> settlements(String email, Long workspaceId, LocalDate from, LocalDate to,
                                                                        int page, int size) {
        validatePeriod(from, to);
        return fetch(email, workspaceId, token -> converter.toSettlements(client.settlements(token, from, to, page, size), page));
    }

    public NaverResponses.Page<NaverResponses.Sales> sales(String email, Long workspaceId, LocalDate from, LocalDate to,
                                                            int page, int size) {
        var lastMonth = LocalDate.now(SEOUL).withDayOfMonth(1).minusDays(1);
        if (to.isAfter(lastMonth)) throw new ApiException(NaverConnectionErrorCode.SALES_PERIOD_INVALID);
        validatePeriod(from, to);
        return fetch(email, workspaceId, token -> converter.toSales(client.sales(token, from, to, page, size), page));
    }

    private void validatePeriod(LocalDate from, LocalDate to) {
        if (from.isAfter(to) || to.isAfter(from.plusMonths(1).minusDays(1))) {
            throw new ApiException(NaverConnectionErrorCode.REPORT_PERIOD_INVALID);
        }
    }

    private <T> T fetch(String email, Long workspaceId, Function<String, T> query) {
        var session = store.session(email, workspaceId);
        if (session.reusable()) {
            try {
                return query.apply(session.token());
            } catch (ApiException exception) {
                if (exception.getCodeIfs() != NaverCommerceErrorCode.TOKEN_EXPIRED) throw exception;
            }
        }
        var renewed = client.token(session.credentials());
        store.saveToken(email, workspaceId, session, renewed);
        return query.apply(renewed.accessToken());
    }
}
