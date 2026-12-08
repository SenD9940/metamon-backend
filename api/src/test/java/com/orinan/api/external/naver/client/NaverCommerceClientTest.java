package com.orinan.api.external.naver.client;

import com.orinan.api.domain.naver.converter.NaverConverter;
import com.orinan.api.external.naver.model.NaverCommerceModels.Credentials;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.http.HttpMethod.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class NaverCommerceClientTest {

    private static final String URL = "https://api.commerce.naver.com/external";

    private final RestClient.Builder rest = RestClient.builder().baseUrl(URL);
    private final MockRestServiceServer server = MockRestServiceServer.bindTo(rest).build();
    private final NaverCommerceClient client = new NaverCommerceClient(rest.build(),
            Clock.fixed(Instant.ofEpochMilli(1643961623299L), ZoneOffset.UTC));
    private final NaverConverter converter = new NaverConverter();

    @Test
    void exchangesSignedSelfCredentialsUsingFormEncoding() {
        server.expect(requestTo(URL + "/v1/oauth2/token"))
                .andExpect(method(POST))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_FORM_URLENCODED))
                .andExpect(content().string(containsString("type=SELF")))
                .andExpect(content().string(containsString("grant_type=client_credentials")))
                .andExpect(content().string(containsString("client_id=aaaabbbbcccc")))
                .andExpect(content().string(containsString("timestamp=1643961623299")))
                .andExpect(content().string(containsString("client_secret_sign=JDJhJDEwJGFiY2RlZmdoaWprbG1ub3BxcnN0dXVCVldZSk42T0VPdEx1OFY0cDQxa2IuTnpVaUEzbmsy")))
                .andRespond(withSuccess("""
                        {"access_token":"fixture-token","expires_in":10800,"token_type":"Bearer"}
                        """, MediaType.APPLICATION_JSON));

        var token = client.token(new Credentials("aaaabbbbcccc", "$2a$10$abcdefghijklmnopqrstuv"));
        assertThat(token.accessToken()).isEqualTo("fixture-token");
        assertThat(token.expiresIn()).isEqualTo(10800L);
        server.verify();
    }

    @Test
    void searchesByOriginNumberAndReturnsSmartStoreChannelProductsOnly() {
        server.expect(requestTo(URL + "/v1/products/search"))
                .andExpect(method(POST)).andExpect(header("Authorization", "Bearer fixture-token"))
                .andExpect(content().json("""
                        {"page":1,"size":25,"orderType":"NO","searchKeywordType":"PRODUCT_NO","originProductNos":[321]}
                        """))
                .andRespond(withSuccess("""
                        {"totalPages":2,"contents":[{"channelProducts":[
                          {"channelProductNo":10,"originProductNo":321,"channelServiceType":"WINDOW","name":"다른 채널"},
                          {"channelProductNo":11,"originProductNo":321,"channelServiceType":"STOREFARM",
                           "name":"스마트스토어 상품","statusType":"SALE","salePrice":15000,"stockQuantity":2}
                        ]}]}
                        """, MediaType.APPLICATION_JSON));

        var page = converter.toProducts(client.products("fixture-token", 321L, 1, 25), 1);
        assertThat(page.hasNext()).isTrue();
        assertThat(page.rows()).singleElement().satisfies(row -> {
            assertThat(row.number()).isEqualTo("11");
            assertThat(row.name()).isEqualTo("스마트스토어 상품");
        });
        server.verify();
    }

    @Test
    void encodesKoreanOrderWindowAndMapsOnlyOrderFieldsUsedByTheScreen() {
        var from = OffsetDateTime.parse("2026-11-30T00:00:00+09:00");
        var to = OffsetDateTime.parse("2026-11-30T23:59:59.999+09:00");
        server.expect(requestTo(URL + "/v1/pay-order/seller/product-orders?from=2026-11-30T00%3A00%3A00.000%2B09%3A00"
                        + "&to=2026-11-30T23%3A59%3A59.999%2B09%3A00&rangeType=ORDERED_DATETIME"
                        + "&page=1&pageSize=25&quantityClaimCompatibility=true&productOrderStatuses=PAYED"))
                .andExpect(method(GET)).andExpect(header("Authorization", "Bearer fixture-token"))
                .andRespond(withSuccess("""
                        {"data":{"contents":[{"productOrderId":"10001","content":{
                          "order":{"orderId":"20001","orderDate":"2026-11-30T08:30:00+09:00","paymentDate":"2026-11-30T09:00:00+09:00","ordererName":"비공개"},
                          "productOrder":{"productName":"주문 상품","productOrderStatus":"PAYED","quantity":3,
                            "totalPaymentAmount":20000,"shippingAddress":{"baseAddress":"비공개"}}
                        }}],"pagination":{"page":1,"size":25,"hasNext":true}}}
                        """, MediaType.APPLICATION_JSON));

        var page = converter.toOrders(client.orders("fixture-token", from, to, "PAYED", 1, 25), 1);
        assertThat(page.hasNext()).isTrue();
        assertThat(page.rows()).singleElement().satisfies(row -> {
            assertThat(row.orderId()).isEqualTo("20001");
            assertThat(row.orderedAt()).isEqualTo("2026-11-30T08:30:00+09:00");
            assertThat(row.name()).isEqualTo("주문 상품");
            assertThat(row.paymentAmount()).isEqualTo(20000L);
            assertThat(row.toString()).doesNotContain("비공개");
        });
        server.verify();
    }

    @Test
    void readsSettlementAndVatSalesFromTheirOwnEndpoints() {
        var from = LocalDate.of(2026, 11, 1);
        var to = LocalDate.of(2026, 11, 30);
        var query = "?startDate=2026-11-01&endDate=2026-11-30&pageNumber=1&pageSize=25";
        server.expect(requestTo(URL + "/v1/pay-settle/settle/daily" + query))
                .andRespond(withSuccess("""
                        {"elements":[{"settleExpectDate":"2026-11-26","paySettleAmount":14000,
                         "commissionSettleAmount":-400,"settleAmount":13600,"accountNo":"비공개"}],
                         "pagination":{"page":1,"totalPages":2}}
                        """, MediaType.APPLICATION_JSON));
        server.expect(requestTo(URL + "/v1/pay-settle/vat/daily" + query))
                .andRespond(withSuccess("""
                        {"elements":[{"settleBasisDate":"2026-11-26","totalSalesAmount":21000,
                         "taxationSalesAmount":20000,"taxExemptionSalesAmount":1000}],"pagination":{"page":1,"totalPages":1}}
                        """, MediaType.APPLICATION_JSON));

        var settlement = converter.toSettlements(client.settlements("fixture-token", from, to, 1, 25), 1);
        assertThat(settlement.hasNext()).isTrue();
        assertThat(settlement.rows().getFirst().commission()).isEqualByComparingTo("-400");
        assertThat(settlement.rows().getFirst().toString()).doesNotContain("비공개");
        var sales = converter.toSales(client.sales("fixture-token", from, to, 1, 25), 1);
        assertThat(sales.hasNext()).isFalse();
        assertThat(sales.rows().getFirst().totalAmount()).isEqualByComparingTo("21000");
        server.verify();
    }
}
