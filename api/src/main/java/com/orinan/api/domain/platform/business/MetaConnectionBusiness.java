package com.orinan.api.domain.platform.business;

import com.orinan.api.common.annotation.Business;
import com.orinan.api.common.exception.ApiException;
import com.orinan.api.domain.platform.controller.model.MetaConnectionModels;
import com.orinan.api.domain.platform.controller.model.PlatformResponses;
import com.orinan.api.domain.platform.converter.MetaConnectionConverter;
import com.orinan.api.external.meta.client.MetaGraphClient;
import com.orinan.api.external.meta.client.MetaGraphClient.AdEdge;
import com.orinan.api.external.meta.error.MetaErrorCode;
import com.orinan.api.external.meta.model.MetaGraphModels;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;

@Business
@RequiredArgsConstructor
public class MetaConnectionBusiness {

    private static final int ACCOUNT_PAGES = 5;

    private final MetaConnectionStore store;
    private final MetaGraphClient graph;
    private final MetaConnectionConverter converter;

    public MetaConnectionModels.Authorization start(String email, Long workspaceId) {
        var state = UUID.randomUUID().toString();
        var url = graph.authorizationUri(state);
        store.start(email, workspaceId, state);
        return new MetaConnectionModels.Authorization(url.toString(), state);
    }

    public MetaConnectionModels.AccountOptions exchange(String email, Long workspaceId, MetaConnectionModels.Exchange request) {
        var flowId = store.claim(email, workspaceId, request.state());
        var token = graph.exchangeCode(request.code());
        var options = accounts(flowId, token.accessToken());
        store.authorize(email, workspaceId, flowId, token);
        return options;
    }

    public PlatformResponses.Connection select(String email, Long workspaceId, MetaConnectionModels.SelectAccount request) {
        var flow = store.authorized(email, workspaceId, request.flowId());
        var account = accounts(flow.getId(), flow.getAccessToken()).accounts().stream()
                .filter(option -> option.id().equals(request.accountId())).findFirst()
                .orElseThrow(() -> new ApiException(MetaErrorCode.PERMISSION_REQUIRED));
        return store.link(email, workspaceId, flow.getId(), account);
    }

    public MetaConnectionModels.AdsPage ads(String email, Long workspaceId, AdEdge edge, String after) {
        var connection = store.connection(email, workspaceId);
        var page = graph.ads(connection.getAccessToken(), connection.getExternalAccountId(), edge, after);
        return new MetaConnectionModels.AdsPage(page.items().stream().filter(ad -> ad.id() != null)
                .map(converter::toAd).toList(), page.nextCursor());
    }

    public MetaConnectionModels.Spend spend(String email, Long workspaceId) {
        var connection = store.connection(email, workspaceId);
        var items = graph.spend(connection.getAccessToken(), connection.getExternalAccountId()).items();
        if (items.isEmpty()) return new MetaConnectionModels.Spend(BigDecimal.ZERO, connection.getCurrency());
        var insight = items.getFirst();
        return new MetaConnectionModels.Spend(insight.spend(), insight.accountCurrency() == null
                ? connection.getCurrency() : insight.accountCurrency());
    }

    private MetaConnectionModels.AccountOptions accounts(Long flowId, String token) {
        var accounts = new LinkedHashMap<String, MetaConnectionModels.Account>();
        String cursor = null;
        for (int index = 0; index < ACCOUNT_PAGES; index++) {
            var page = graph.accounts(token, cursor);
            for (MetaGraphModels.Account account : page.items()) {
                if (account.id() != null && account.id().matches("act_[0-9]{1,32}")) {
                    accounts.putIfAbsent(account.id(), converter.toAccount(account));
                }
            }
            cursor = page.nextCursor();
            if (cursor == null) break;
        }
        if (accounts.isEmpty()) throw new ApiException(MetaErrorCode.NO_ACCOUNTS);
        return new MetaConnectionModels.AccountOptions(flowId, List.copyOf(accounts.values()), cursor != null);
    }
}
